package br.com.estudo.ticket_flow.integration.notification.impl;

import br.com.estudo.ticket_flow.entity.Chamado;
import br.com.estudo.ticket_flow.entity.Comentario;
import br.com.estudo.ticket_flow.entity.Usuario;
import br.com.estudo.ticket_flow.enums.PerfilUsuario;
import br.com.estudo.ticket_flow.enums.PrioridadeChamado;
import br.com.estudo.ticket_flow.enums.StatusChamado;
import br.com.estudo.ticket_flow.integration.notification.NotificationClient;
import br.com.estudo.ticket_flow.integration.notification.dto.NotificationRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationIntegrationServiceImplTest {

    @Mock
    private NotificationClient notificationClient;

    private NotificationIntegrationServiceImpl notificationIntegrationService;

    @BeforeEach
    void setUp() {
        notificationIntegrationService = new NotificationIntegrationServiceImpl(notificationClient);
    }

    @Test
    void deveEnviarNotificacaoDeChamadoCriado() {
        Chamado chamado = createChamado();

        notificationIntegrationService.notificarChamadoCriado(chamado);

        ArgumentCaptor<NotificationRequest> captor = ArgumentCaptor.forClass(NotificationRequest.class);
        verify(notificationClient).createNotification(captor.capture());
        assertTrue(captor.getValue().getSubject().contains("Chamado criado"));
    }

    @Test
    void deveIgnorarFalhaDoClientSemPropagarExcecao() {
        Chamado chamado = createChamado();
        org.mockito.Mockito.doThrow(new IllegalStateException("Falha HTTP"))
                .when(notificationClient)
                .createNotification(org.mockito.ArgumentMatchers.any(NotificationRequest.class));

        assertDoesNotThrow(() -> notificationIntegrationService.notificarChamadoResolvido(chamado));
    }

    @Test
    void deveEnviarNotificacaoDeComentarioAdicionado() {
        Comentario comentario = new Comentario();
        comentario.setId(20L);
        comentario.setChamado(createChamado());
        comentario.setAutor(comentario.getChamado().getUsuarioSolicitante());
        comentario.setMensagem("Novo comentario");

        notificationIntegrationService.notificarComentarioAdicionado(comentario);

        ArgumentCaptor<NotificationRequest> captor = ArgumentCaptor.forClass(NotificationRequest.class);
        verify(notificationClient).createNotification(captor.capture());
        assertTrue(captor.getValue().getSubject().contains("Novo comentario"));
    }

    private Chamado createChamado() {
        Usuario solicitante = new Usuario();
        solicitante.setId(1L);
        solicitante.setNome("Cliente");
        solicitante.setEmail("cliente@ticketflow.local");
        solicitante.setSenha("hash");
        solicitante.setPerfil(PerfilUsuario.CLIENTE);
        solicitante.setAtivo(true);

        Usuario responsavel = new Usuario();
        responsavel.setId(2L);
        responsavel.setNome("Atendente");
        responsavel.setEmail("atendente@ticketflow.local");
        responsavel.setSenha("hash");
        responsavel.setPerfil(PerfilUsuario.ATENDENTE);
        responsavel.setAtivo(true);

        Chamado chamado = new Chamado();
        chamado.setId(10L);
        chamado.setTitulo("Internet lenta");
        chamado.setDescricao("Descricao");
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setPrioridade(PrioridadeChamado.MEDIA);
        chamado.setUsuarioSolicitante(solicitante);
        chamado.setResponsavel(responsavel);
        return chamado;
    }
}
