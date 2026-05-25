package br.com.estudo.ticket_flow.service.impl;

import br.com.estudo.ticket_flow.dto.ChamadoCreateRequest;
import br.com.estudo.ticket_flow.dto.ChamadoResponse;
import br.com.estudo.ticket_flow.dto.ChamadoUpdateRequest;
import br.com.estudo.ticket_flow.entity.Chamado;
import br.com.estudo.ticket_flow.entity.Usuario;
import br.com.estudo.ticket_flow.enums.PerfilUsuario;
import br.com.estudo.ticket_flow.enums.PrioridadeChamado;
import br.com.estudo.ticket_flow.enums.StatusChamado;
import br.com.estudo.ticket_flow.exception.BusinessException;
import br.com.estudo.ticket_flow.integration.AfterCommitExecutor;
import br.com.estudo.ticket_flow.integration.notification.NotificationIntegrationService;
import br.com.estudo.ticket_flow.mapper.ChamadoMapper;
import br.com.estudo.ticket_flow.repository.ChamadoRepository;
import br.com.estudo.ticket_flow.repository.UsuarioRepository;
import br.com.estudo.ticket_flow.security.CurrentUserService;
import br.com.estudo.ticket_flow.security.TicketFlowUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.lenient;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChamadoServiceImplTest {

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

    private ChamadoServiceImpl chamadoService;

    @BeforeEach
    void setUp() {
        lenient().doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(afterCommitExecutor).execute(any(Runnable.class));

        chamadoService = new ChamadoServiceImpl(
                chamadoRepository,
                usuarioRepository,
                new ChamadoMapper(),
                currentUserService,
                notificationIntegrationService,
                afterCommitExecutor
        );
    }

    @Test
    void deveCriarChamadoComStatusAberto() {
        Usuario solicitante = criarUsuario(1L, PerfilUsuario.CLIENTE);
        TicketFlowUserDetails userDetails = new TicketFlowUserDetails(
                1L,
                solicitante.getEmail(),
                "hash",
                PerfilUsuario.CLIENTE,
                true
        );

        when(currentUserService.getAuthenticatedUser()).thenReturn(userDetails);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(solicitante));
        when(chamadoRepository.save(any(Chamado.class))).thenAnswer(invocation -> {
            Chamado chamado = invocation.getArgument(0);
            chamado.setId(10L);
            return chamado;
        });

        ChamadoResponse response = chamadoService.criar(ChamadoCreateRequest.builder()
                .titulo("Chamado 1")
                .descricao("Descricao")
                .prioridade(PrioridadeChamado.MEDIA)
                .usuarioSolicitanteId(1L)
                .build());

        assertEquals(StatusChamado.ABERTO, response.getStatus());
        assertEquals(1L, response.getUsuarioSolicitanteId());
        verify(notificationIntegrationService).notificarChamadoCriado(any(Chamado.class));
    }

    @Test
    void deveBloquearClienteAoBuscarChamadoDeOutroUsuario() {
        Usuario solicitante = criarUsuario(2L, PerfilUsuario.CLIENTE);
        Chamado chamado = criarChamado(10L, solicitante);

        when(currentUserService.getAuthenticatedUser()).thenReturn(new TicketFlowUserDetails(
                1L,
                "cliente1@ticketflow.com",
                "hash",
                PerfilUsuario.CLIENTE,
                true
        ));
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(BusinessException.class, () -> chamadoService.buscarPorId(10L));
    }

    @Test
    void devePreencherDataConclusaoAoResolverChamado() {
        Usuario solicitante = criarUsuario(1L, PerfilUsuario.CLIENTE);
        Usuario responsavel = criarUsuario(3L, PerfilUsuario.ATENDENTE);
        Chamado chamado = criarChamado(10L, solicitante);

        when(currentUserService.getAuthenticatedUser()).thenReturn(new TicketFlowUserDetails(
                99L,
                "admin@ticketflow.com",
                "hash",
                PerfilUsuario.ADMIN,
                true
        ));
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(responsavel));
        when(chamadoRepository.save(any(Chamado.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ChamadoResponse response = chamadoService.atualizar(10L, ChamadoUpdateRequest.builder()
                .status(StatusChamado.RESOLVIDO)
                .responsavelId(3L)
                .build());

        assertEquals(StatusChamado.RESOLVIDO, response.getStatus());
        assertEquals(3L, response.getResponsavelId());
        assertNotNull(response.getDataConclusao());

        ArgumentCaptor<Chamado> captor = ArgumentCaptor.forClass(Chamado.class);
        verify(chamadoRepository).save(captor.capture());
        assertNotNull(captor.getValue().getDataConclusao());
        verify(notificationIntegrationService).notificarChamadoAtribuido(any(Chamado.class));
        verify(notificationIntegrationService).notificarChamadoResolvido(any(Chamado.class));
    }

    @Test
    void adminDeveVisualizarTodosOsChamados() {
        Usuario solicitante1 = criarUsuario(1L, PerfilUsuario.CLIENTE);
        Usuario solicitante2 = criarUsuario(2L, PerfilUsuario.CLIENTE);
        Chamado chamado1 = criarChamado(10L, solicitante1);
        Chamado chamado2 = criarChamado(11L, solicitante2);

        when(currentUserService.getAuthenticatedUser()).thenReturn(new TicketFlowUserDetails(
                99L,
                "admin@ticketflow.com",
                "hash",
                PerfilUsuario.ADMIN,
                true
        ));
        when(chamadoRepository.findAll(any(Specification.class), any(Sort.class)))
                .thenReturn(List.of(chamado1, chamado2));

        List<ChamadoResponse> response = chamadoService.listar();

        assertEquals(2, response.size());
        assertEquals(10L, response.get(0).getId());
        assertEquals(11L, response.get(1).getId());
    }

    private Usuario criarUsuario(Long id, PerfilUsuario perfil) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNome("Usuario " + id);
        usuario.setEmail("usuario" + id + "@ticketflow.com");
        usuario.setSenha("hash");
        usuario.setPerfil(perfil);
        usuario.setAtivo(true);
        return usuario;
    }

    private Chamado criarChamado(Long id, Usuario solicitante) {
        Chamado chamado = new Chamado();
        chamado.setId(id);
        chamado.setTitulo("Chamado");
        chamado.setDescricao("Descricao");
        chamado.setPrioridade(PrioridadeChamado.MEDIA);
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setUsuarioSolicitante(solicitante);
        return chamado;
    }
}
