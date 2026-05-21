package br.com.estudo.ticket_flow.service;

import br.com.estudo.ticket_flow.dto.UsuarioResponse;

import java.util.List;

public interface UsuarioService {

    List<UsuarioResponse> listar();

    UsuarioResponse buscarPorId(Long id);
}
