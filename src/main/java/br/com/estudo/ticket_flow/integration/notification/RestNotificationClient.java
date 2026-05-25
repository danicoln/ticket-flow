package br.com.estudo.ticket_flow.integration.notification;

import br.com.estudo.ticket_flow.integration.notification.dto.NotificationRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RestNotificationClient implements NotificationClient {

    private final RestClient notificationRestClient;

    public RestNotificationClient(RestClient notificationRestClient) {
        this.notificationRestClient = notificationRestClient;
    }

    @Override
    public void createNotification(NotificationRequest request) {
        notificationRestClient.post()
                .uri("/notifications")
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}
