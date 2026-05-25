package br.com.estudo.notification_service.mapper;

import br.com.estudo.notification_service.dto.NotificationCreateRequest;
import br.com.estudo.notification_service.dto.NotificationResponse;
import br.com.estudo.notification_service.entity.NotificationLog;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationLog toEntity(NotificationCreateRequest request) {
        NotificationLog notificationLog = new NotificationLog();
        notificationLog.setRecipient(request.getRecipient());
        notificationLog.setSubject(request.getSubject());
        notificationLog.setMessage(request.getMessage());
        return notificationLog;
    }

    public NotificationResponse toResponse(NotificationLog notificationLog) {
        return NotificationResponse.builder()
                .id(notificationLog.getId())
                .recipient(notificationLog.getRecipient())
                .subject(notificationLog.getSubject())
                .message(notificationLog.getMessage())
                .status(notificationLog.getStatus())
                .attempts(notificationLog.getAttempts())
                .createdAt(notificationLog.getCreatedAt())
                .processedAt(notificationLog.getProcessedAt())
                .errorMessage(notificationLog.getErrorMessage())
                .build();
    }
}
