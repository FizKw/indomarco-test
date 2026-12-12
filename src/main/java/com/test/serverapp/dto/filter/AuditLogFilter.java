package com.test.serverapp.dto.filter;

public record AuditLogFilter(
        String entityType,
        Long entityId,
        String action
) {
}
