package com.company.cms4.repository;

import com.company.cms4.entity.Cms4Enums.AuditAction;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Repository;

@Repository
public class AuditLogRepository {
    private final List<AuditLog> logs = new CopyOnWriteArrayList<>();

    public AuditLog append(String actor, AuditAction action, String targetType, String targetId, String result, String summary, Map<String, Object> details) {
        var log = new AuditLog(UUID.randomUUID().toString(), actor, action.name(), targetType, targetId, result, summary, details, Instant.now());
        logs.add(log);
        return log;
    }

    public List<AuditLog> list(String action, String actor) {
        return logs.stream()
            .filter(log -> action == null || action.isBlank() || log.action().equalsIgnoreCase(action))
            .filter(log -> actor == null || actor.isBlank() || log.actor().equalsIgnoreCase(actor))
            .sorted(Comparator.comparing(AuditLog::occurredAt).reversed())
            .toList();
    }

    public record AuditLog(
        String id,
        String actor,
        String action,
        String targetType,
        String targetId,
        String result,
        String summary,
        Map<String, Object> details,
        Instant occurredAt
    ) {
    }
}
