package br.com.conexo.api.security;

import br.com.conexo.api.entity.Perfil;
import br.com.conexo.api.entity.Usuario;
import br.com.conexo.api.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "JWT_SECRET=segredo-apenas-para-testes-das-contas-0123456789",
        "spring.datasource.url=jdbc:h2:mem:conexo-contas;DB_CLOSE_DELAY=-1"
})
class ContasDeTesteIntegrationTest {
    private static final Pattern BCRYPT = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

    @Autowired
    UsuarioRepository usuarios;

    @Test
    void responsavelTemId1() {
        verificar(1L, Perfil.RESPONSAVEL);
    }

    @Test
    void adminTemId2() {
        verificar(2L, Perfil.ADMIN);
    }

    @Test
    void asDuasContasTemCpfsDiferentes() {
        Usuario responsavel = usuarios.findById(1L).orElseThrow();
        Usuario admin = usuarios.findById(2L).orElseThrow();
        assertThat(responsavel.getCpf()).isNotEqualTo(admin.getCpf());
    }

    private void verificar(Long id, Perfil perfil) {
        Usuario usuario = usuarios.findById(id)
                .orElseThrow(() -> new AssertionError("Usuário " + id + " não existe: confira o data.sql"));

        assertThat(usuario.getPerfil()).isEqualTo(perfil);
        assertThat(usuario.getCpf())
                .as("CPF do usuário %d (preencha o data.sql)", id)
                .matches("\\d{11}");
        assertThat(usuario.getSenhaHash())
                .as("senha_hash do usuário %d deve ser um hash BCrypt (preencha o data.sql)", id)
                .matches(BCRYPT);
    }
}
