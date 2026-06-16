package com.company.cms4.service;

import com.company.cms4.dto.DocumentDtos.SystemSettingResponse;
import com.company.cms4.dto.DocumentDtos.SystemSettingUpdateRequest;
import com.company.cms4.entity.Cms4Enums.AuditAction;
import com.company.cms4.entity.Cms4Enums.RoleCode;
import com.company.cms4.repository.SystemSettingRepository;
import com.company.cms4.security.CmsPrincipal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SystemSettingService {
    private final SystemSettingRepository systemSettingRepository;
    private final AuditLogService auditLogService;

    public SystemSettingService(SystemSettingRepository systemSettingRepository, AuditLogService auditLogService) {
        this.systemSettingRepository = systemSettingRepository;
        this.auditLogService = auditLogService;
    }

    public List<SystemSettingResponse> list(CmsPrincipal principal) {
        principal.requireAny(RoleCode.OPERATOR, RoleCode.SUPER_ADMIN);
        return systemSettingRepository.list().stream().map(this::toResponse).toList();
    }

    public SystemSettingResponse update(String key, SystemSettingUpdateRequest request, CmsPrincipal principal) {
        principal.requireAny(RoleCode.SUPER_ADMIN);
        var setting = systemSettingRepository.save(key, request.value(), request.secret(), principal.id());
        auditLogService.success(principal.id(), AuditAction.SETTING_UPDATE, "SYSTEM_SETTING", key, "System setting updated");
        return toResponse(setting);
    }

    private SystemSettingResponse toResponse(SystemSettingRepository.SystemSetting setting) {
        return new SystemSettingResponse(
            setting.key(),
            setting.secret() ? "********" : setting.value(),
            setting.secret(),
            setting.updatedAt(),
            setting.updatedBy()
        );
    }
}
