package br.com.estudo.notification_service.controller;

import br.com.estudo.notification_service.dto.NotificationCreateRequest;
import br.com.estudo.notification_service.dto.NotificationResponse;
import br.com.estudo.notification_service.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NotificationResponse create(@Valid @RequestBody NotificationCreateRequest request) {
        return notificationService.create(request);
    }

    @GetMapping
    public List<NotificationResponse> list() {
        return notificationService.list();
    }

    @GetMapping("/{id}")
    public NotificationResponse findById(@PathVariable("id") Long id) {
        return notificationService.findById(id);
    }
}
