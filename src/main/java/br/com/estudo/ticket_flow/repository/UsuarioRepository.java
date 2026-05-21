package br.com.estudo.ticket_flow.repository;

import br.com.estudo.ticket_flow.entity.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends BaseRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);
}
