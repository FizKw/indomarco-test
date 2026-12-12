package com.test.serverapp.service;

import com.test.serverapp.dto.PageResponse;
import com.test.serverapp.dto.filter.AuditLogFilter;
import com.test.serverapp.dto.response.AuditLogResponse;
import com.test.serverapp.model.AuditLog;
import com.test.serverapp.repository.AuditLogRepository;
import com.test.serverapp.repository.specification.AuditLogSpecification;
import com.test.serverapp.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class AuditService {

    public static final String CREATE = "CREATE";
    public static final String UPDATE = "UPDATE";
    public static final String DELETE = "DELETE";

    public static final String PROVINCE = "PROVINCE";
    public static final String BRANCH = "BRANCH";
    public static final String STORE = "STORE";
    public static final String USER_WHITELIST = "USER_WHITELIST";
    public static final String USER = "USER";

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public void record(String entityType, Long entityId, String action, Object data, UserPrincipal principal) {
        AuditLog entry = new AuditLog();
        entry.setEntityType(entityType);
        entry.setEntityId(entityId);
        entry.setAction(action);
        entry.setActorId(principal.id());
        entry.setActorEmail(principal.email());
        if (data != null) {
            entry.setData(objectMapper.writeValueAsString(data));
        }
        auditLogRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditLogResponse> getAll(AuditLogFilter filter, Pageable pageable) {
        return PageResponse.of(auditLogRepository
                .findAll(AuditLogSpecification.from(filter), pageable)
                .map(AuditLogResponse::of));
    }
}
