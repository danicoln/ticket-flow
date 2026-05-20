package br.com.estudo.ticket_flow.repository;

import br.com.estudo.ticket_flow.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
}
