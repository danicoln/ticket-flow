package br.com.estudo.notification_service.service.impl;

import br.com.estudo.notification_service.entity.NotificationLog;
import br.com.estudo.notification_service.enums.NotificationStatus;
import br.com.estudo.notification_service.repository.NotificationLogRepository;
import br.com.estudo.notification_service.service.NotificationAsyncProcessor;
import br.com.estudo.notification_service.service.NotificationDeliverySimulator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class NotificationAsyncProcessorImpl implements NotificationAsyncProcessor {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationAsyncProcessorImpl.class);
    private static final String INTERRUPTION_MESSAGE = "Processamento interrompido";

    private final NotificationLogRepository notificationLogRepository;
    private final NotificationDeliverySimulator notificationDeliverySimulator;

    public NotificationAsyncProcessorImpl(
            NotificationLogRepository notificationLogRepository,
            NotificationDeliverySimulator notificationDeliverySimulator
    ) {
        this.notificationLogRepository = notificationLogRepository;
        this.notificationDeliverySimulator = notificationDeliverySimulator;
    }

    @Override
    @Async("notificationTaskExecutor")
    public void processAsync(Long notificationId) {
        NotificationLog notificationLog = notificationLogRepository.findById(notificationId).orElse(null);
        if (notificationLog == null) {
            LOGGER.warn(
                    "Notificacao {} nao encontrada para processamento async na thread {}",
                    notificationId,
                    Thread.currentThread().getName()
            );
            return;
        }

        try {
            markAsProcessing(notificationLog);
            notificationDeliverySimulator.simulate(notificationLog);
            markAsSent(notificationLog);

            LOGGER.info(
                    "Notificacao {} processada com sucesso na thread {}",
                    notificationId,
                    Thread.currentThread().getName()
            );
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            markAsFailed(notificationLog, INTERRUPTION_MESSAGE);

            LOGGER.warn(
                    "Notificacao {} interrompida durante processamento na thread {}",
                    notificationId,
                    Thread.currentThread().getName(),
                    exception
            );
        } catch (Exception exception) {
            markAsFailed(notificationLog, exception.getMessage());

            LOGGER.error(
                    "Falha ao processar notificacao {} na thread {}",
                    notificationId,
                    Thread.currentThread().getName(),
                    exception
            );
        }
    }

    private void markAsProcessing(NotificationLog notificationLog) {
        notificationLog.setStatus(NotificationStatus.PROCESSING);
        notificationLog.setAttempts(notificationLog.getAttempts() + 1);
        notificationLog.setErrorMessage(null);
        notificationLogRepository.save(notificationLog);
    }

    private void markAsSent(NotificationLog notificationLog) {
        notificationLog.setStatus(NotificationStatus.SENT);
        notificationLog.setProcessedAt(OffsetDateTime.now());
        notificationLog.setErrorMessage(null);
        notificationLogRepository.save(notificationLog);
    }

    private void markAsFailed(NotificationLog notificationLog, String errorMessage) {
        notificationLog.setStatus(NotificationStatus.FAILED);
        notificationLog.setProcessedAt(OffsetDateTime.now());
        notificationLog.setErrorMessage(errorMessage == null ? "Falha no processamento da notificacao" : errorMessage);
        notificationLogRepository.save(notificationLog);
    }
}
