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

/**
 * Controller das mensagens: recebe as chamadas do aplicativo em /api/mensagens
 * e repassa para o MensagemService. Não tem regra de negócio.
 *
 * Todas as rotas exigem JWT (configurado pelo SecurityConfig do Arthur).
 * O usuário logado vem do parâmetro Authentication: getName() devolve o CPF
 * que está dentro do token. O app nunca informa o remetente no corpo.
 */
@RestController
@RequestMapping("/api/mensagens")
public class MensagemController {

    private final MensagemService mensagemService;

    // O Spring entrega o MensagemService pronto (injeção de dependência).
    public MensagemController(MensagemService mensagemService) {
        this.mensagemService = mensagemService;
    }

    // GET /api/mensagens
    // Recebe: apenas o token (Authorization: Bearer ...).
    // Faz: pede ao service as mensagens da conversa do usuário logado.
    // Devolve: 200 e a lista de mensagens, da mais antiga para a mais nova.
    @GetMapping
    public List<MensagemResponse> listar(Authentication authentication) {
        return mensagemService.listar(authentication.getName());
    }

    // GET /api/mensagens/{id}
    // Recebe: o id na URL e o token.
    // Faz: busca uma mensagem da conversa do usuário.
    // Devolve: 200 e a mensagem, ou 404 se não existir ou for de outra conversa.
    @GetMapping("/{id}")
    public MensagemResponse buscar(@PathVariable Long id, Authentication authentication) {
        return mensagemService.buscar(id, authentication.getName());
    }

    // POST /api/mensagens
    // Recebe: {"texto": "Boa tarde!"} e o token.
    // Faz: cria a mensagem; o remetente é o usuário do token e a data é definida pelo servidor.
    // Devolve: 201 e a mensagem criada, ou 400 se o texto for vazio ou passar de 1000 caracteres.
    @PostMapping
    public ResponseEntity<MensagemResponse> criar(@RequestBody MensagemRequest request,
                                                  Authentication authentication) {
        MensagemResponse criada = mensagemService.criar(authentication.getName(), request.texto());
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    // PUT /api/mensagens/{id}
    // Recebe: o id na URL, {"texto": "novo texto"} e o token.
    // Faz: altera o texto, somente se a mensagem foi enviada pelo próprio usuário.
    // Devolve: 200 e a mensagem editada; 400 texto inválido; 403 mensagem de outro usuário; 404 não existe.
    @PutMapping("/{id}")
    public MensagemResponse editar(@PathVariable Long id, @RequestBody MensagemRequest request,
                                   Authentication authentication) {
        return mensagemService.editar(id, authentication.getName(), request.texto());
    }

    // DELETE /api/mensagens/{id}
    // Recebe: o id na URL e o token.
    // Faz: apaga a mensagem, somente se foi enviada pelo próprio usuário.
    // Devolve: 204 sem corpo; 403 mensagem de outro usuário; 404 não existe.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id, Authentication authentication) {
        mensagemService.excluir(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
