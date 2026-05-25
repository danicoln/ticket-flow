package br.com.estudo.notification_service.service;

import br.com.estudo.notification_service.config.NotificationProcessingProperties;
import br.com.estudo.notification_service.entity.NotificationLog;
import org.springframework.stereotype.Component;

@Component
public class NotificationDeliverySimulator {

    private final NotificationProcessingProperties notificationProcessingProperties;

    public NotificationDeliverySimulator(NotificationProcessingProperties notificationProcessingProperties) {
        this.notificationProcessingProperties = notificationProcessingProperties;
    }

    public void simulate(NotificationLog notificationLog) throws InterruptedException {
        Thread.sleep(notificationProcessingProperties.getDelayMs());
    }
}
