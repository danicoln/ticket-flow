package br.com.estudo.ticket_flow.repository;

import br.com.estudo.ticket_flow.entity.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComentarioRepository extends JpaRepository<Comentario, Long> {
}
