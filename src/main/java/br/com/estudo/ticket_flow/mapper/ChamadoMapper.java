package br.com.estudo.ticket_flow.mapper;

import br.com.estudo.ticket_flow.dto.ChamadoCreateRequest;
import br.com.estudo.ticket_flow.dto.ChamadoResponse;
import br.com.estudo.ticket_flow.dto.ChamadoUpdateRequest;
import br.com.estudo.ticket_flow.entity.Chamado;
import org.springframework.stereotype.Component;

@Component
public class ChamadoMapper {

    public Chamado toEntity(ChamadoCreateRequest request) {
        Chamado chamado = new Chamado();
        chamado.setTitulo(request.getTitulo());
        chamado.setDescricao(request.getDescricao());
        chamado.setPrioridade(request.getPrioridade());
        return chamado;
    }

    public void updateEntity(Chamado chamado, ChamadoUpdateRequest request) {
        if (request.getTitulo() != null) {
            chamado.setTitulo(request.getTitulo());
        }
        if (request.getDescricao() != null) {
            chamado.setDescricao(request.getDescricao());
        }
        if (request.getStatus() != null) {
            chamado.setStatus(request.getStatus());
        }
        if (request.getPrioridade() != null) {
            chamado.setPrioridade(request.getPrioridade());
        }
    }

    public ChamadoResponse toResponse(Chamado chamado) {
        Long responsavelId = chamado.getResponsavel() != null ? chamado.getResponsavel().getId() : null;

        return ChamadoResponse.builder()
                .id(chamado.getId())
                .titulo(chamado.getTitulo())
                .descricao(chamado.getDescricao())
                .status(chamado.getStatus())
                .prioridade(chamado.getPrioridade())
                .usuarioSolicitanteId(chamado.getUsuarioSolicitante().getId())
                .responsavelId(responsavelId)
                .createdAt(chamado.getCreatedAt())
                .updatedAt(chamado.getUpdatedAt())
                .dataConclusao(chamado.getDataConclusao())
                .build();
    }
}
