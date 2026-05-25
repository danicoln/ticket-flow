package br.com.estudo.ticket_flow.integration.notification.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class NotificationRequest {

    private final String recipient;
    private final String subject;
    private final String message;
}
