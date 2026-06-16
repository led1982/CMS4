package com.company.cms4.controller;

import com.company.cms4.dto.DocumentDtos.BackupHistoryResponse;
import com.company.cms4.dto.DocumentDtos.BackupRequest;
import com.company.cms4.dto.DocumentDtos.SystemHealthResponse;
import com.company.cms4.dto.DocumentDtos.SystemSettingResponse;
import com.company.cms4.dto.DocumentDtos.SystemSettingUpdateRequest;
import com.company.cms4.security.CmsPrincipal;
import com.company.cms4.security.SecurityConfig;
import com.company.cms4.service.BackupRestoreService;
import com.company.cms4.service.SystemHealthService;
import com.company.cms4.service.SystemSettingService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminOperationsController {
    private final SystemHealthService systemHealthService;
    private final SystemSettingService systemSettingService;
    private final BackupRestoreService backupRestoreService;

    public AdminOperationsController(SystemHealthService systemHealthService, SystemSettingService systemSettingService, BackupRestoreService backupRestoreService) {
        this.systemHealthService = systemHealthService;
        this.systemSettingService = systemSettingService;
        this.backupRestoreService = backupRestoreService;
    }

    @GetMapping("/system/health")
    public SystemHealthResponse health(@RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        return systemHealthService.health(CmsPrincipal.fromHeader(user));
    }

    @GetMapping("/settings")
    public List<SystemSettingResponse> settings(@RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        return systemSettingService.list(CmsPrincipal.fromHeader(user));
    }

    @PatchMapping("/settings/{key}")
    public SystemSettingResponse updateSetting(
        @PathVariable String key,
        @RequestBody SystemSettingUpdateRequest request,
        @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user
    ) {
        return systemSettingService.update(key, request, CmsPrincipal.fromHeader(user));
    }

    @GetMapping("/backups")
    public List<BackupHistoryResponse> backups(@RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        return backupRestoreService.list(CmsPrincipal.fromHeader(user));
    }

    @PostMapping("/backups")
    public BackupHistoryResponse createBackup(
        @RequestBody(required = false) BackupRequest request,
        @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user
    ) {
        return backupRestoreService.create(request, CmsPrincipal.fromHeader(user));
    }

    @PostMapping("/backups/{backupId}/restore")
    public BackupHistoryResponse restore(@PathVariable String backupId, @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        return backupRestoreService.restore(backupId, CmsPrincipal.fromHeader(user));
    }
}
