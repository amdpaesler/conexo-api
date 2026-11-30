package br.com.conexo.api.repository;

import br.com.conexo.api.entity.Mensagem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {
    // Consulta apenas mensagens nas quais o usuário participa.
    @Query("select m from Mensagem m where m.remetente.id = :usuarioId or m.destinatario.id = :usuarioId order by m.dataHora asc, m.id asc")
    List<Mensagem> buscarPorParticipante(@Param("usuarioId") Long usuarioId);
}
