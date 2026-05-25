package br.com.estudo.notification_service.config;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "notification.processing")
public class NotificationProcessingProperties {

    @Min(0)
    private long delayMs = 1000;
}
