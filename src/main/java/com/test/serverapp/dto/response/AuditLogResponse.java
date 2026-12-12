package com.test.serverapp.dto.response;

import com.test.serverapp.model.AuditLog;

import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
        String entityType,
        Long entityId,
        String action,
        String data,
        Long actorId,
        String actorEmail,
        LocalDateTime createdAt
) {

    public static AuditLogResponse of(AuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getEntityType(),
                log.getEntityId(),
                log.getAction(),
                log.getData(),
                log.getActorId(),
                log.getActorEmail(),
                log.getCreatedAt());
    }
}
