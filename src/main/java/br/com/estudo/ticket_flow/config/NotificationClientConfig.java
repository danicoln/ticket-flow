package br.com.estudo.ticket_flow.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(NotificationClientProperties.class)
public class NotificationClientConfig {

    @Bean
    public RestClient notificationRestClient(NotificationClientProperties notificationClientProperties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(notificationClientProperties.getConnectTimeoutMs());
        requestFactory.setReadTimeout(notificationClientProperties.getReadTimeoutMs());

        return RestClient.builder()
                .baseUrl(notificationClientProperties.getBaseUrl())
                .requestFactory(requestFactory)
                .build();
    }
}
