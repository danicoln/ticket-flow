package br.com.estudo.ticket_flow.integration.notification.impl;

import br.com.estudo.ticket_flow.entity.Chamado;
import br.com.estudo.ticket_flow.entity.Comentario;
import br.com.estudo.ticket_flow.integration.notification.NotificationClient;
import br.com.estudo.ticket_flow.integration.notification.NotificationIntegrationService;
import br.com.estudo.ticket_flow.integration.notification.dto.NotificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationIntegrationServiceImpl implements NotificationIntegrationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationIntegrationServiceImpl.class);

    private final NotificationClient notificationClient;

    public NotificationIntegrationServiceImpl(NotificationClient notificationClient) {
        this.notificationClient = notificationClient;
    }

    @Override
    public void notificarChamadoCriado(Chamado chamado) {
        sendSafely(
                NotificationRequest.builder()
                        .recipient(chamado.getUsuarioSolicitante().getEmail())
                        .subject("Chamado criado: " + chamado.getTitulo())
                        .message("O chamado " + chamado.getId() + " foi criado com status " + chamado.getStatus() + ".")
                        .build(),
                "chamado_criado",
                chamado.getId()
        );
    }

    @Override
    public void notificarChamadoAtribuido(Chamado chamado) {
        if (chamado.getResponsavel() == null) {
            return;
        }

        sendSafely(
                NotificationRequest.builder()
                        .recipient(chamado.getResponsavel().getEmail())
                        .subject("Chamado atribuido: " + chamado.getTitulo())
                        .message("O chamado " + chamado.getId() + " foi atribuido para voce.")
                        .build(),
                "chamado_atribuido",
                chamado.getId()
        );
    }

    @Override
    public void notificarChamadoResolvido(Chamado chamado) {
        sendSafely(
                NotificationRequest.builder()
                        .recipient(chamado.getUsuarioSolicitante().getEmail())
                        .subject("Chamado resolvido: " + chamado.getTitulo())
                        .message("O chamado " + chamado.getId() + " foi resolvido.")
                        .build(),
                "chamado_resolvido",
                chamado.getId()
        );
    }

    @Override
    public void notificarComentarioAdicionado(Comentario comentario) {
        sendSafely(
                NotificationRequest.builder()
                        .recipient(comentario.getChamado().getUsuarioSolicitante().getEmail())
                        .subject("Novo comentario no chamado: " + comentario.getChamado().getTitulo())
                        .message("O chamado " + comentario.getChamado().getId() + " recebeu um novo comentario.")
                        .build(),
                "comentario_adicionado",
                comentario.getChamado().getId()
        );
    }

    private void sendSafely(NotificationRequest request, String eventType, Long chamadoId) {
        try {
            notificationClient.createNotification(request);
        } catch (Exception exception) {
            LOGGER.error(
                    "Falha ao comunicar o notification-service. evento={}, chamadoId={}, recipient={}",
                    eventType,
                    chamadoId,
                    request.getRecipient(),
                    exception
            );
        }
    }
}
