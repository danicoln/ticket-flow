package br.com.estudo.ticket_flow.service.impl;

import br.com.estudo.ticket_flow.dto.ComentarioCreateRequest;
import br.com.estudo.ticket_flow.entity.Chamado;
import br.com.estudo.ticket_flow.entity.Usuario;
import br.com.estudo.ticket_flow.enums.PerfilUsuario;
import br.com.estudo.ticket_flow.enums.PrioridadeChamado;
import br.com.estudo.ticket_flow.enums.StatusChamado;
import br.com.estudo.ticket_flow.exception.BusinessException;
import br.com.estudo.ticket_flow.mapper.ComentarioMapper;
import br.com.estudo.ticket_flow.repository.ChamadoRepository;
import br.com.estudo.ticket_flow.repository.ComentarioRepository;
import br.com.estudo.ticket_flow.repository.UsuarioRepository;
import br.com.estudo.ticket_flow.security.CurrentUserService;
import br.com.estudo.ticket_flow.security.TicketFlowUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComentarioServiceImplTest {

    @Mock
    private ComentarioRepository comentarioRepository;

    @Mock
    private ChamadoRepository chamadoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private CurrentUserService currentUserService;

    private ComentarioServiceImpl comentarioService;

    @BeforeEach
    void setUp() {
        comentarioService = new ComentarioServiceImpl(
                comentarioRepository,
                chamadoRepository,
                usuarioRepository,
                new ComentarioMapper(),
                currentUserService
        );
    }

    @Test
    void deveBloquearComentarioEmChamadoCancelado() {
        ComentarioCreateRequest request = ComentarioCreateRequest.builder()
                .autorId(1L)
                .mensagem("Teste")
                .build();

        Usuario solicitante = new Usuario();
        solicitante.setId(1L);
        solicitante.setPerfil(PerfilUsuario.CLIENTE);
        solicitante.setAtivo(true);

        Chamado chamado = new Chamado();
        chamado.setId(10L);
        chamado.setTitulo("Chamado cancelado");
        chamado.setDescricao("Descricao");
        chamado.setPrioridade(PrioridadeChamado.MEDIA);
        chamado.setStatus(StatusChamado.CANCELADO);
        chamado.setUsuarioSolicitante(solicitante);

        when(currentUserService.getAuthenticatedUser()).thenReturn(new TicketFlowUserDetails(
                1L,
                "cliente@ticketflow.com",
                "hash",
                PerfilUsuario.CLIENTE,
                true
        ));
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(BusinessException.class, () -> comentarioService.criar(10L, request));
    }
}
