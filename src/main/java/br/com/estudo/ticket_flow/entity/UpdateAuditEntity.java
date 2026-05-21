package br.com.estudo.ticket_flow.entity;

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
public abstract class UpdateAuditEntity extends CreationAuditEntity {

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
}
