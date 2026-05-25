package br.com.estudo.ticket_flow.integration.notification;

import br.com.estudo.ticket_flow.integration.notification.dto.NotificationRequest;

public interface NotificationClient {

    void createNotification(NotificationRequest request);
}
