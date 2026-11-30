package br.com.conexo.api.service;

import br.com.conexo.api.dto.MensagemResponse;
import br.com.conexo.api.entity.Mensagem;
import br.com.conexo.api.entity.Perfil;
import br.com.conexo.api.entity.Usuario;
import br.com.conexo.api.repository.MensagemRepository;
import br.com.conexo.api.repository.UsuarioRepository;
import br.com.conexo.api.util.CpfUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Service das mensagens: concentra as regras de negócio do CRUD.
 * Recebe o CPF do usuário logado (vindo do JWT) e devolve sempre DTOs,
 * nunca a entidade. Quando uma regra é violada, lança MensagemException
 * com o código HTTP correspondente (400, 403 ou 404).
 */
@Service
public class MensagemService {

    // Regra do PDF: texto com no máximo 1000 caracteres.
    private static final int LIMITE_CARACTERES = 1000;

    private final MensagemRepository mensagemRepository;
    private final UsuarioRepository usuarioRepository;

    // O Spring entrega os dois repositórios prontos (injeção de dependência).
    public MensagemService(MensagemRepository mensagemRepository, UsuarioRepository usuarioRepository) {
        this.mensagemRepository = mensagemRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Recebe: CPF do usuário logado.
    // Faz: busca as mensagens em que ele é remetente ou destinatário, da mais antiga para a mais nova.
    // Devolve: lista de MensagemResponse.
    @Transactional(readOnly = true)
    public List<MensagemResponse> listar(String cpf) {
        Usuario usuario = buscarUsuarioAutenticado(cpf);
        return mensagemRepository.buscarPorParticipante(usuario.getId())
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    // Recebe: id da mensagem e CPF do usuário logado.
    // Faz: busca a mensagem, desde que ela pertença à conversa do usuário.
    // Devolve: MensagemResponse, ou erro 404.
    @Transactional(readOnly = true)
    public MensagemResponse buscar(Long id, String cpf) {
        Usuario usuario = buscarUsuarioAutenticado(cpf);
        return paraResponse(buscarMensagemDaConversa(id, usuario));
    }

    // Recebe: CPF do usuário logado e o texto enviado pelo app.
    // Faz: valida o texto, define o destinatário (o outro usuário) e grava a data/hora atual.
    // Devolve: a mensagem criada, ou erro 400 se o texto for inválido.
    @Transactional
    public MensagemResponse criar(String cpf, String texto) {
        Usuario remetente = buscarUsuarioAutenticado(cpf);
        String textoValido = validarTexto(texto);
        Usuario destinatario = buscarOutroUsuario(remetente);

        Instant agora = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        Mensagem mensagem = new Mensagem(textoValido, agora, remetente, destinatario);
        return paraResponse(mensagemRepository.save(mensagem));
    }

    // Recebe: id da mensagem, CPF do usuário logado e o novo texto.
    // Faz: confere que a mensagem é da conversa (404) e foi enviada por ele (403), valida o texto (400) e altera.
    // Devolve: a mensagem editada.
    @Transactional
    public MensagemResponse editar(Long id, String cpf, String texto) {
        Usuario usuario = buscarUsuarioAutenticado(cpf);
        Mensagem mensagem = buscarMensagemDaConversa(id, usuario);
        exigirAutoria(mensagem, usuario);

        mensagem.setTexto(validarTexto(texto));
        return paraResponse(mensagemRepository.save(mensagem));
    }

    // Recebe: id da mensagem e CPF do usuário logado.
    // Faz: confere que a mensagem é da conversa (404) e foi enviada por ele (403), e apaga o registro.
    // Devolve: nada (o controller responde 204).
    @Transactional
    public void excluir(Long id, String cpf) {
        Usuario usuario = buscarUsuarioAutenticado(cpf);
        Mensagem mensagem = buscarMensagemDaConversa(id, usuario);
        exigirAutoria(mensagem, usuario);

        mensagemRepository.delete(mensagem);
    }

    // O CPF vem de Authentication.getName() (JWT do Arthur). Nunca vem do corpo da requisição.
    private Usuario buscarUsuarioAutenticado(String cpf) {
        return usuarioRepository.findByCpf(CpfUtils.normalizar(cpf))
                .orElseThrow(() -> new MensagemException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado."));
    }

    // O destinatário é "o outro usuário" da conversa: quem tem o perfil oposto ao do remetente.
    private Usuario buscarOutroUsuario(Usuario remetente) {
        Perfil perfilOposto = remetente.getPerfil() == Perfil.ADMIN ? Perfil.RESPONSAVEL : Perfil.ADMIN;
        return usuarioRepository.findAll().stream()
                .filter(u -> u.getPerfil() == perfilOposto)
                .findFirst()
                .orElseThrow(() -> new MensagemException(HttpStatus.NOT_FOUND, "Destinatário não encontrado."));
    }

    // Mensagem que não existe ou em que o usuário não participa -> 404.
    private Mensagem buscarMensagemDaConversa(Long id, Usuario usuario) {
        Mensagem mensagem = mensagemRepository.findById(id)
                .orElseThrow(() -> new MensagemException(HttpStatus.NOT_FOUND, "Mensagem não encontrada."));

        boolean participa = mensagem.getRemetente().getId().equals(usuario.getId())
                || mensagem.getDestinatario().getId().equals(usuario.getId());
        if (!participa) {
            throw new MensagemException(HttpStatus.NOT_FOUND, "Mensagem não encontrada.");
        }
        return mensagem;
    }

    // Só o autor pode editar ou excluir -> senão 403.
    private void exigirAutoria(Mensagem mensagem, Usuario usuario) {
        if (!mensagem.getRemetente().getId().equals(usuario.getId())) {
            throw new MensagemException(HttpStatus.FORBIDDEN, "Você só pode alterar mensagens enviadas por você.");
        }
    }

    // Texto vazio ou com mais de 1000 caracteres -> 400.
    private String validarTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new MensagemException(HttpStatus.BAD_REQUEST, "O texto da mensagem não pode ser vazio.");
        }
        String limpo = texto.trim();
        if (limpo.length() > LIMITE_CARACTERES) {
            throw new MensagemException(HttpStatus.BAD_REQUEST,
                    "O texto da mensagem não pode ter mais de " + LIMITE_CARACTERES + " caracteres.");
        }
        return limpo;
    }

    // Converte a entidade no formato do PDF. ADMIN = "escola", RESPONSAVEL = "responsavel".
    private MensagemResponse paraResponse(Mensagem mensagem) {
        String autor = mensagem.getRemetente().getPerfil() == Perfil.ADMIN ? "escola" : "responsavel";
        return new MensagemResponse(mensagem.getId(), mensagem.getTexto(), autor, mensagem.getDataHora());
    }
}
