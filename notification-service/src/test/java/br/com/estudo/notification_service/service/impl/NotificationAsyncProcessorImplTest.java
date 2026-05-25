package br.com.estudo.notification_service.service.impl;

import br.com.estudo.notification_service.entity.NotificationLog;
import br.com.estudo.notification_service.enums.NotificationStatus;
import br.com.estudo.notification_service.repository.NotificationLogRepository;
import br.com.estudo.notification_service.service.NotificationDeliverySimulator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationAsyncProcessorImplTest {

    @Mock
    private NotificationLogRepository notificationLogRepository;

    @Mock
    private NotificationDeliverySimulator notificationDeliverySimulator;

    private NotificationAsyncProcessorImpl notificationAsyncProcessor;

    @BeforeEach
    void setUp() {
        notificationAsyncProcessor = new NotificationAsyncProcessorImpl(
                notificationLogRepository,
                notificationDeliverySimulator
        );
    }

    @AfterEach
    void clearInterruptionFlag() {
        Thread.interrupted();
    }

    @Test
    void deveAtualizarStatusParaSentQuandoProcessamentoForConcluido() throws Exception {
        NotificationLog notificationLog = createNotificationLog();
        List<NotificationLog> savedStates = new ArrayList<>();

        when(notificationLogRepository.findById(1L)).thenReturn(Optional.of(notificationLog));
        when(notificationLogRepository.save(any(NotificationLog.class))).thenAnswer(invocation -> {
            NotificationLog current = invocation.getArgument(0);
            savedStates.add(copyOf(current));
            return current;
        });

        notificationAsyncProcessor.processAsync(1L);

        NotificationLog processingState = savedStates.get(0);
        NotificationLog sentState = savedStates.get(1);

        assertEquals(NotificationStatus.PROCESSING, processingState.getStatus());
        assertEquals(1, processingState.getAttempts());
        assertEquals(NotificationStatus.SENT, sentState.getStatus());
        assertEquals(1, sentState.getAttempts());
        assertNotNull(sentState.getProcessedAt());
    }

    @Test
    void deveAtualizarStatusParaFailedQuandoSimulacaoFalhar() throws Exception {
        NotificationLog notificationLog = createNotificationLog();
        List<NotificationLog> savedStates = new ArrayList<>();

        when(notificationLogRepository.findById(1L)).thenReturn(Optional.of(notificationLog));
        when(notificationLogRepository.save(any(NotificationLog.class))).thenAnswer(invocation -> {
            NotificationLog current = invocation.getArgument(0);
            savedStates.add(copyOf(current));
            return current;
        });
        org.mockito.Mockito.doThrow(new IllegalStateException("Falha simulada no envio"))
                .when(notificationDeliverySimulator)
                .simulate(notificationLog);

        notificationAsyncProcessor.processAsync(1L);

        NotificationLog failedState = savedStates.get(1);
        assertEquals(NotificationStatus.FAILED, failedState.getStatus());
        assertEquals(1, failedState.getAttempts());
        assertNotNull(failedState.getProcessedAt());
        assertEquals("Falha simulada no envio", failedState.getErrorMessage());
    }

    @Test
    void deveRestaurarInterrupcaoEAtualizarStatusParaFailed() throws Exception {
        NotificationLog notificationLog = createNotificationLog();
        List<NotificationLog> savedStates = new ArrayList<>();

        when(notificationLogRepository.findById(1L)).thenReturn(Optional.of(notificationLog));
        when(notificationLogRepository.save(any(NotificationLog.class))).thenAnswer(invocation -> {
            NotificationLog current = invocation.getArgument(0);
            savedStates.add(copyOf(current));
            return current;
        });
        org.mockito.Mockito.doThrow(new InterruptedException("Interrompido"))
                .when(notificationDeliverySimulator)
                .simulate(notificationLog);

        notificationAsyncProcessor.processAsync(1L);

        NotificationLog failedState = savedStates.get(1);
        assertEquals(NotificationStatus.FAILED, failedState.getStatus());
        assertEquals(1, failedState.getAttempts());
        assertNotNull(failedState.getProcessedAt());
        assertEquals("Processamento interrompido", failedState.getErrorMessage());
        assertTrue(Thread.currentThread().isInterrupted());
    }

    private NotificationLog createNotificationLog() {
        NotificationLog notificationLog = new NotificationLog();
        notificationLog.setId(1L);
        notificationLog.setRecipient("cliente@ticketflow.local");
        notificationLog.setSubject("Assunto");
        notificationLog.setMessage("Mensagem");
        notificationLog.setStatus(NotificationStatus.PENDING);
        notificationLog.setAttempts(0);
        return notificationLog;
    }

    private NotificationLog copyOf(NotificationLog source) {
        NotificationLog target = new NotificationLog();
        target.setId(source.getId());
        target.setRecipient(source.getRecipient());
        target.setSubject(source.getSubject());
        target.setMessage(source.getMessage());
        target.setStatus(source.getStatus());
        target.setAttempts(source.getAttempts());
        target.setCreatedAt(source.getCreatedAt());
        target.setProcessedAt(source.getProcessedAt());
        target.setErrorMessage(source.getErrorMessage());
        return target;
    }
}
