package br.com.estudo.notification_service.dto;

import br.com.estudo.notification_service.enums.NotificationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private Long id;
    private String recipient;
    private String subject;
    private String message;
    private NotificationStatus status;
    private Integer attempts;
    private OffsetDateTime createdAt;
    private OffsetDateTime processedAt;
    private String errorMessage;
}
