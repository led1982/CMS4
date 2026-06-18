package com.company.cms4.repository;

import com.company.cms4.exception.GlobalExceptionHandler.Cms4Exception;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class BackupHistoryRepository {
    private final Map<String, BackupHistory> histories = new ConcurrentHashMap<>();

    public BackupHistory save(String type, String status, String storageReference, String details, Instant finishedAt) {
        var history = new BackupHistory(UUID.randomUUID().toString(), type, status, storageReference, details, Instant.now(), finishedAt);
        histories.put(history.id(), history);
        return history;
    }

    public BackupHistory get(String id) {
        var history = histories.get(id);
        if (history == null) {
            throw Cms4Exception.notFound("Backup history was not found.");
        }
        return history;
    }

    public List<BackupHistory> list() {
        return histories.values().stream().sorted(Comparator.comparing(BackupHistory::startedAt).reversed()).toList();
    }

    public record BackupHistory(String id, String type, String status, String storageReference, String details, Instant startedAt, Instant finishedAt) {
    }
}
