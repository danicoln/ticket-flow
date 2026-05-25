package br.com.estudo.ticket_flow.service.impl;

import br.com.estudo.ticket_flow.dto.ComentarioCreateRequest;
import br.com.estudo.ticket_flow.entity.Chamado;
import br.com.estudo.ticket_flow.entity.Comentario;
import br.com.estudo.ticket_flow.entity.Usuario;
import br.com.estudo.ticket_flow.enums.PerfilUsuario;
import br.com.estudo.ticket_flow.enums.PrioridadeChamado;
import br.com.estudo.ticket_flow.enums.StatusChamado;
import br.com.estudo.ticket_flow.exception.BusinessException;
import br.com.estudo.ticket_flow.integration.AfterCommitExecutor;
import br.com.estudo.ticket_flow.integration.notification.NotificationIntegrationService;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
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

    @Mock
    private NotificationIntegrationService notificationIntegrationService;

    @Mock
    private AfterCommitExecutor afterCommitExecutor;

    private ComentarioServiceImpl comentarioService;

    @BeforeEach
    void setUp() {
        lenient().doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(afterCommitExecutor).execute(any(Runnable.class));

        comentarioService = new ComentarioServiceImpl(
                comentarioRepository,
                chamadoRepository,
                usuarioRepository,
                new ComentarioMapper(),
                currentUserService,
                notificationIntegrationService,
                afterCommitExecutor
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

    @Test
    void deveDispararNotificacaoAoCriarComentarioComSucesso() {
        ComentarioCreateRequest request = ComentarioCreateRequest.builder()
                .autorId(2L)
                .mensagem("Novo comentario")
                .build();

        Usuario solicitante = new Usuario();
        solicitante.setId(1L);
        solicitante.setPerfil(PerfilUsuario.CLIENTE);
        solicitante.setAtivo(true);
        solicitante.setEmail("cliente@ticketflow.local");

        Usuario autor = new Usuario();
        autor.setId(2L);
        autor.setPerfil(PerfilUsuario.ATENDENTE);
        autor.setAtivo(true);
        autor.setEmail("atendente@ticketflow.local");

        Chamado chamado = new Chamado();
        chamado.setId(10L);
        chamado.setTitulo("Chamado");
        chamado.setDescricao("Descricao");
        chamado.setPrioridade(PrioridadeChamado.MEDIA);
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setUsuarioSolicitante(solicitante);

        when(currentUserService.getAuthenticatedUser()).thenReturn(new TicketFlowUserDetails(
                2L,
                "atendente@ticketflow.local",
                "hash",
                PerfilUsuario.ATENDENTE,
                true
        ));
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(autor));
        when(comentarioRepository.save(any(Comentario.class))).thenAnswer(invocation -> {
            Comentario comentario = invocation.getArgument(0);
            comentario.setId(20L);
            return comentario;
        });

        comentarioService.criar(10L, request);

        verify(notificationIntegrationService).notificarComentarioAdicionado(any(Comentario.class));
    }
}
