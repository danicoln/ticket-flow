package br.com.estudo.notification_service.service.impl;

import br.com.estudo.notification_service.dto.NotificationCreateRequest;
import br.com.estudo.notification_service.dto.NotificationResponse;
import br.com.estudo.notification_service.entity.NotificationLog;
import br.com.estudo.notification_service.enums.NotificationStatus;
import br.com.estudo.notification_service.mapper.NotificationMapper;
import br.com.estudo.notification_service.repository.NotificationLogRepository;
import br.com.estudo.notification_service.service.NotificationAsyncProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationLogRepository notificationLogRepository;

    @Mock
    private NotificationAsyncProcessor notificationAsyncProcessor;

    private NotificationServiceImpl notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationServiceImpl(
                notificationLogRepository,
                new NotificationMapper(),
                notificationAsyncProcessor
        );
    }

    @Test
    void deveCriarNotificacaoComoPendingEDispararProcessamentoAsync() {
        when(notificationLogRepository.save(any(NotificationLog.class))).thenAnswer(invocation -> {
            NotificationLog notificationLog = invocation.getArgument(0);
            notificationLog.setId(1L);
            return notificationLog;
        });

        NotificationResponse response = notificationService.create(NotificationCreateRequest.builder()
                .recipient("cliente@ticketflow.local")
                .subject("Chamado criado")
                .message("Seu chamado foi registrado")
                .build());

        ArgumentCaptor<NotificationLog> captor = ArgumentCaptor.forClass(NotificationLog.class);
        verify(notificationLogRepository).save(captor.capture());
        verify(notificationAsyncProcessor).processAsync(1L);

        NotificationLog savedNotification = captor.getValue();
        assertEquals(NotificationStatus.PENDING, savedNotification.getStatus());
        assertEquals(0, savedNotification.getAttempts());
        assertNotNull(savedNotification.getCreatedAt());
        assertEquals(NotificationStatus.PENDING, response.getStatus());
    }
}
