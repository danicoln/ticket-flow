package br.com.estudo.ticket_flow.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "notification.client")
public class NotificationClientProperties {

    @NotBlank
    private String baseUrl = "http://localhost:8089";

    @Min(1)
    private int connectTimeoutMs = 2000;

    @Min(1)
    private int readTimeoutMs = 3000;
}
