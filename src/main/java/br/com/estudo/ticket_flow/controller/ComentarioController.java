package br.com.estudo.ticket_flow.controller;

import br.com.estudo.ticket_flow.dto.ComentarioCreateRequest;
import br.com.estudo.ticket_flow.dto.ComentarioResponse;
import br.com.estudo.ticket_flow.service.ComentarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/chamados/{chamadoId}/comentarios")
public class ComentarioController {

    private final ComentarioService comentarioService;

    public ComentarioController(ComentarioService comentarioService) {
        this.comentarioService = comentarioService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ComentarioResponse criar(
            @PathVariable Long chamadoId,
            @Valid @RequestBody ComentarioCreateRequest request
    ) {
        return comentarioService.criar(chamadoId, request);
    }

    @GetMapping
    public List<ComentarioResponse> listar(@PathVariable Long chamadoId) {
        return comentarioService.listarPorChamadoId(chamadoId);
    }
}
