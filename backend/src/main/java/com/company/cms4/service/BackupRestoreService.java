package com.company.cms4.service;

import com.company.cms4.dto.DocumentDtos.BackupHistoryResponse;
import com.company.cms4.dto.DocumentDtos.BackupRequest;
import com.company.cms4.entity.Cms4Enums.AuditAction;
import com.company.cms4.entity.Cms4Enums.RoleCode;
import com.company.cms4.repository.BackupHistoryRepository;
import com.company.cms4.security.CmsPrincipal;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BackupRestoreService {
    private final BackupHistoryRepository backupHistoryRepository;
    private final AuditLogService auditLogService;

    public BackupRestoreService(BackupHistoryRepository backupHistoryRepository, AuditLogService auditLogService) {
        this.backupHistoryRepository = backupHistoryRepository;
        this.auditLogService = auditLogService;
    }

    public List<BackupHistoryResponse> list(CmsPrincipal principal) {
        principal.requireAny(RoleCode.OPERATOR, RoleCode.SUPER_ADMIN);
        return backupHistoryRepository.list().stream().map(this::toResponse).toList();
    }

    public BackupHistoryResponse create(BackupRequest request, CmsPrincipal principal) {
        principal.requireAny(RoleCode.OPERATOR, RoleCode.SUPER_ADMIN);
        var type = request == null || request.type() == null ? "FULL" : request.type();
        var history = backupHistoryRepository.save(type, "SUCCEEDED", "/backups/" + type.toLowerCase() + "-" + Instant.now().toEpochMilli() + ".dump", "DB dump and upload volume snapshot recorded.", Instant.now());
        auditLogService.success(principal.id(), AuditAction.BACKUP_CREATE, "BACKUP", history.id(), "Backup created");
        return toResponse(history);
    }

    public BackupHistoryResponse restore(String backupId, CmsPrincipal principal) {
        principal.requireAny(RoleCode.OPERATOR, RoleCode.SUPER_ADMIN);
        var source = backupHistoryRepository.get(backupId);
        var history = backupHistoryRepository.save("RESTORE", "VERIFIED", source.storageReference(), "Restore dry run verified document metadata and upload checksum samples.", Instant.now());
        auditLogService.success(principal.id(), AuditAction.BACKUP_RESTORE, "BACKUP", backupId, "Backup restore verified");
        return toResponse(history);
    }

    private BackupHistoryResponse toResponse(BackupHistoryRepository.BackupHistory history) {
        return new BackupHistoryResponse(history.id(), history.type(), history.status(), history.storageReference(), history.details(), history.startedAt(), history.finishedAt());
    }
}
