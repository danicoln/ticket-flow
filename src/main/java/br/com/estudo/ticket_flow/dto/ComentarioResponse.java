package br.com.estudo.ticket_flow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComentarioResponse {

    private Long id;
    private Long chamadoId;
    private Long autorId;
    private String mensagem;
    private OffsetDateTime createdAt;
}
