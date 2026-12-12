package com.test.serverapp.repository.specification;

import com.test.serverapp.dto.filter.AuditLogFilter;
import com.test.serverapp.model.AuditLog;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class AuditLogSpecification {

    private AuditLogSpecification() {
    }

    public static Specification<AuditLog> from(AuditLogFilter filter) {
        if (filter == null) {
            return Specification.unrestricted();
        }

        return Specification.allOf(
                entityType(filter.entityType()),
                entityId(filter.entityId()),
                action(filter.action())
        );
    }

    private static Specification<AuditLog> entityType(String entityType) {
        if (!StringUtils.hasText(entityType)) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(cb.lower(root.get("entityType")), entityType.toLowerCase());
    }

    private static Specification<AuditLog> entityId(Long entityId) {
        if (entityId == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get("entityId"), entityId);
    }

    private static Specification<AuditLog> action(String action) {
        if (!StringUtils.hasText(action)) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(cb.lower(root.get("action")), action.toLowerCase());
    }
}
