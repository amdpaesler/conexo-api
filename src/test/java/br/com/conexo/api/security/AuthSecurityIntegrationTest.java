package br.com.conexo.api.security;

import br.com.conexo.api.entity.Perfil;
import br.com.conexo.api.entity.Usuario;
import br.com.conexo.api.repository.UsuarioRepository;
import br.com.conexo.api.service.JwtService;
import tools.jackson.databind.ObjectMapper;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "JWT_SECRET=" + AuthSecurityIntegrationTest.SEGREDO,
        "spring.datasource.url=jdbc:h2:mem:conexo-test;DB_CLOSE_DELAY=-1"
})
@AutoConfigureMockMvc
class AuthSecurityIntegrationTest {
    static final String SEGREDO = "segredo-apenas-para-testes-automatizados-0123456789";
    static final String OUTRO_SEGREDO = "outro-segredo-diferente-para-testes-9876543210";
    static final String CPF = "52998224725";
    static final String SENHA = "senha-de-teste";

    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtService jwtService;
    @Autowired JwtDecoder jwtDecoder;
    @Autowired ObjectMapper mapper;

    @BeforeEach
    void criarUsuario() {
        usuarios.deleteAll();
        usuarios.save(new Usuario("Teste", CPF, passwordEncoder.encode(SENHA), Perfil.RESPONSAVEL));
    }

    private String json(String cpf, String senha) {
        return "{\"cpf\":\"%s\",\"senha\":\"%s\"}".formatted(cpf, senha);
    }

    private String logar() throws Exception {
        MvcResult r = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(CPF, SENHA)))
                .andExpect(status().isOk())
                .andReturn();
        return mapper.readTree(r.getResponse().getContentAsString()).get("token").asText();
    }

    private String tokenAssinado(String segredo, Instant emissao, Instant expiracao) {
        var chave = new SecretKeySpec(segredo.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        var encoder = new NimbusJwtEncoder(new ImmutableSecret<>(chave));
        var claims = JwtClaimsSet.builder()
                .subject(CPF).issuedAt(emissao).expiresAt(expiracao)
                .claim("perfil", "RESPONSAVEL")
                .build();
        return encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }

    @Test
    void repositorioEncontraUsuarioPeloCpf() {
        assertThat(usuarios.findByCpf(CPF)).isPresent();
        assertThat(usuarios.findByCpf("00000000000")).isEmpty();
    }

    @Test
    void senhaEstaArmazenadaComoBCrypt() {
        assertThat(usuarios.findByCpf(CPF).orElseThrow().getSenhaHash()).startsWith("$2");
    }

    @Test
    void loginValidoRetornaTokenEDadosSemSegredos() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(json(CPF, SENHA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Teste"))
                .andExpect(jsonPath("$.perfil").value("RESPONSAVEL"))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void loginAceitaCpfFormatado() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json("529.982.247-25", SENHA)))
                .andExpect(status().isOk());
    }

    @Test
    void senhaErradaRetorna401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(CPF, "senha-errada")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cpfInexistenteRetorna401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json("11111111111", SENHA)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void corpoInvalidoRetorna400() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cpf\":\"\",\"senha\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void tokenTemClaimsEValidadeEsperados() {
        Usuario usuario = usuarios.findByCpf(CPF).orElseThrow();
        Jwt jwt = jwtDecoder.decode(jwtService.gerarToken(usuario));

        assertThat(jwt.getSubject()).isEqualTo(CPF);
        assertThat(jwt.<String>getClaim("perfil")).isEqualTo("RESPONSAVEL");
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofHours(2));
    }

    @Test
    void rotaProtegidaSemTokenRetorna401() throws Exception {
        mvc.perform(get("/api/mensagens/_whoami"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rotaProtegidaComTokenValidoExpoeCpfEmGetName() throws Exception {
        mvc.perform(get("/api/mensagens/_whoami").header("Authorization", "Bearer " + logar()))
                .andExpect(status().isOk())
                .andExpect(content().string(CPF));
    }

    @Test
    void perfilViraAuthority() throws Exception {
        mvc.perform(get("/api/mensagens/_roles").header("Authorization", "Bearer " + logar()))
                .andExpect(status().isOk())
                .andExpect(content().string(
    org.hamcrest.Matchers.matchesPattern(
        "ROLE_RESPONSAVEL,FACTOR_BEARER|FACTOR_BEARER,ROLE_RESPONSAVEL"
    )
));
    }

    @Test
    void tokenExpiradoRetorna401() throws Exception {
        String expirado = tokenAssinado(SEGREDO,
                Instant.now().minus(Duration.ofHours(2)),
                Instant.now().minus(Duration.ofHours(1)));

        mvc.perform(get("/api/mensagens/_whoami").header("Authorization", "Bearer " + expirado))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenComAssinaturaIncorretaRetorna401() throws Exception {
        String falso = tokenAssinado(OUTRO_SEGREDO, Instant.now(), Instant.now().plus(Duration.ofHours(2)));

        mvc.perform(get("/api/mensagens/_whoami").header("Authorization", "Bearer " + falso))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenMalformadoRetorna401() throws Exception {
        mvc.perform(get("/api/mensagens/_whoami").header("Authorization", "Bearer isso.nao.eh-jwt"))
                .andExpect(status().isUnauthorized());
    }
}
