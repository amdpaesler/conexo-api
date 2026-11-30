package br.com.conexo.api.service;

import br.com.conexo.api.dto.LoginRequest;
import br.com.conexo.api.dto.LoginResponse;
import br.com.conexo.api.entity.Usuario;
import br.com.conexo.api.repository.UsuarioRepository;
import br.com.conexo.api.util.CpfUtils;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarios,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        String cpf = CpfUtils.normalizar(request.cpf());

        Usuario usuario = usuarios.findByCpf(cpf)
                .filter(u -> passwordEncoder.matches(request.senha(), u.getSenhaHash()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "CPF ou senha inválidos"));

        return new LoginResponse(
                jwtService.gerarToken(usuario),
                usuario.getId(),
                usuario.getNome(),
                usuario.getPerfil());
    }
}
