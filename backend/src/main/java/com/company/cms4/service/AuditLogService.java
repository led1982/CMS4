package com.company.cms4.service;

import com.company.cms4.entity.Cms4Enums.AuditAction;
import com.company.cms4.repository.AuditLogRepository;
import com.company.cms4.repository.AuditLogRepository.AuditLog;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {
    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public AuditLog success(String actor, AuditAction action, String targetType, String targetId, String summary) {
        return auditLogRepository.append(actor, action, targetType, targetId, "SUCCESS", summary, Map.of());
    }

    public AuditLog failure(String actor, AuditAction action, String targetType, String targetId, String summary, String reason) {
        return auditLogRepository.append(actor, action, targetType, targetId, "FAILURE", summary, Map.of("reason", reason));
    }

    public List<AuditLog> list(String action, String actor) {
        return auditLogRepository.list(action, actor);
    }
}
