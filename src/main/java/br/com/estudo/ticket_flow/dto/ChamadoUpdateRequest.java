package br.com.estudo.ticket_flow.dto;

import br.com.estudo.ticket_flow.enums.PrioridadeChamado;
import br.com.estudo.ticket_flow.enums.StatusChamado;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChamadoUpdateRequest {

    private String titulo;
    private String descricao;
    private StatusChamado status;
    private PrioridadeChamado prioridade;
    private Long responsavelId;
}
