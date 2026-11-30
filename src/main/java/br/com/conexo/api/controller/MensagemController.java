package br.com.conexo.api.controller;

import br.com.conexo.api.dto.MensagemRequest;
import br.com.conexo.api.dto.MensagemResponse;
import br.com.conexo.api.service.MensagemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/mensagens")
public class MensagemController {

    private final MensagemService mensagemService;

    public MensagemController(MensagemService mensagemService) {
        this.mensagemService = mensagemService;
    }

    @GetMapping
    public List<MensagemResponse> listar(Authentication authentication) {
        return mensagemService.listar(authentication.getName());
    }

    @GetMapping("/{id}")
    public MensagemResponse buscar(@PathVariable Long id, Authentication authentication) {
        return mensagemService.buscar(id, authentication.getName());
    }

    @PostMapping
    public ResponseEntity<MensagemResponse> criar(@RequestBody MensagemRequest request,
                                                  Authentication authentication) {
        MensagemResponse criada = mensagemService.criar(authentication.getName(), request.texto());
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @PutMapping("/{id}")
    public MensagemResponse editar(@PathVariable Long id, @RequestBody MensagemRequest request,
                                   Authentication authentication) {
        return mensagemService.editar(id, authentication.getName(), request.texto());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id, Authentication authentication) {
        mensagemService.excluir(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}