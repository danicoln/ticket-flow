package br.com.estudo.ticket_flow.service;

import br.com.estudo.ticket_flow.dto.ChamadoCreateRequest;
import br.com.estudo.ticket_flow.dto.ChamadoResponse;
import br.com.estudo.ticket_flow.dto.ChamadoUpdateRequest;

import java.util.List;

public interface ChamadoService {

    ChamadoResponse criar(ChamadoCreateRequest request);

    List<ChamadoResponse> listar();

    ChamadoResponse buscarPorId(Long id);

    ChamadoResponse atualizar(Long id, ChamadoUpdateRequest request);
}
