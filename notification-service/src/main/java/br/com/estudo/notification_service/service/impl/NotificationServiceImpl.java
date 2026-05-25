package br.com.estudo.notification_service.service.impl;

import br.com.estudo.notification_service.dto.NotificationCreateRequest;
import br.com.estudo.notification_service.dto.NotificationResponse;
import br.com.estudo.notification_service.entity.NotificationLog;
import br.com.estudo.notification_service.enums.NotificationStatus;
import br.com.estudo.notification_service.exception.ResourceNotFoundException;
import br.com.estudo.notification_service.mapper.NotificationMapper;
import br.com.estudo.notification_service.repository.NotificationLogRepository;
import br.com.estudo.notification_service.service.NotificationService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationLogRepository notificationLogRepository;
    private final NotificationMapper notificationMapper;

    public NotificationServiceImpl(
            NotificationLogRepository notificationLogRepository,
            NotificationMapper notificationMapper
    ) {
        this.notificationLogRepository = notificationLogRepository;
        this.notificationMapper = notificationMapper;
    }

    @Override
    @Transactional
    public NotificationResponse create(NotificationCreateRequest request) {
        NotificationLog notificationLog = notificationMapper.toEntity(request);
        notificationLog.setStatus(NotificationStatus.PENDING);
        notificationLog.setAttempts(0);
        notificationLog.setCreatedAt(OffsetDateTime.now());

        return notificationMapper.toResponse(notificationLogRepository.save(notificationLog));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> list() {
        return notificationLogRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(notificationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationResponse findById(Long id) {
        NotificationLog notificationLog = notificationLogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notificacao nao encontrada para o id " + id));

        return notificationMapper.toResponse(notificationLog);
    }
}
