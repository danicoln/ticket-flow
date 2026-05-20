package br.com.estudo.ticket_flow.repository;

import br.com.estudo.ticket_flow.entity.Chamado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {
}
