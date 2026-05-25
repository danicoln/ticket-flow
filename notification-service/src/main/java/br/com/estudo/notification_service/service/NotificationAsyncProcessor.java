package br.com.estudo.notification_service.service;

public interface NotificationAsyncProcessor {

    void processAsync(Long notificationId);
}
