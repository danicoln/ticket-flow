package br.com.estudo.notification_service.service;

import br.com.estudo.notification_service.dto.NotificationCreateRequest;
import br.com.estudo.notification_service.dto.NotificationResponse;

import java.util.List;

public interface NotificationService {

    NotificationResponse create(NotificationCreateRequest request);

    List<NotificationResponse> list();

    NotificationResponse findById(Long id);
}
