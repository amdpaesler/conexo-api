package br.com.conexo.api.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Collectors;

@RestController
class WhoAmITestController {
    @GetMapping("/api/mensagens/_whoami")
    String whoami(Authentication auth) {
        return auth.getName();
    }

    @GetMapping("/api/mensagens/_roles")
    String roles(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));
    }
}
