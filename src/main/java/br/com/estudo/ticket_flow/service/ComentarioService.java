package br.com.estudo.ticket_flow.service;

import br.com.estudo.ticket_flow.dto.ComentarioCreateRequest;
import br.com.estudo.ticket_flow.dto.ComentarioResponse;

import java.util.List;

public interface ComentarioService {

    ComentarioResponse criar(Long chamadoId, ComentarioCreateRequest request);

    List<ComentarioResponse> listarPorChamadoId(Long chamadoId);
}
