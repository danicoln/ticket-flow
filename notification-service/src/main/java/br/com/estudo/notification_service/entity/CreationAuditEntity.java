package br.com.estudo.notification_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@MappedSuperclass
public abstract class CreationAuditEntity {

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;
}
