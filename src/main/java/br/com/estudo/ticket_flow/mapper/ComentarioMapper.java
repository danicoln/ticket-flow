package br.com.estudo.ticket_flow.mapper;

import br.com.estudo.ticket_flow.dto.ComentarioCreateRequest;
import br.com.estudo.ticket_flow.dto.ComentarioResponse;
import br.com.estudo.ticket_flow.entity.Comentario;
import org.springframework.stereotype.Component;

@Component
public class ComentarioMapper {

    public Comentario toEntity(ComentarioCreateRequest request) {
        Comentario comentario = new Comentario();
        comentario.setMensagem(request.getMensagem());
        return comentario;
    }

    public ComentarioResponse toResponse(Comentario comentario) {
        return ComentarioResponse.builder()
                .id(comentario.getId())
                .chamadoId(comentario.getChamado().getId())
                .autorId(comentario.getAutor().getId())
                .mensagem(comentario.getMensagem())
                .createdAt(comentario.getCreatedAt())
                .build();
    }
}
