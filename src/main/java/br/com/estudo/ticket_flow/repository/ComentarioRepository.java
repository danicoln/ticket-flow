package br.com.estudo.ticket_flow.repository;

import br.com.estudo.ticket_flow.entity.Comentario;

import java.util.List;

public interface ComentarioRepository extends BaseRepository<Comentario, Long> {

    List<Comentario> findByChamadoIdOrderByCreatedAtAsc(Long chamadoId);
}
