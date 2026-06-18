package com.company.cms4.controller;

import com.company.cms4.entity.Cms4Enums.RoleCode;
import com.company.cms4.repository.AuditLogRepository.AuditLog;
import com.company.cms4.security.CmsPrincipal;
import com.company.cms4.security.SecurityConfig;
import com.company.cms4.service.AuditLogService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/audit-logs")
public class AdminAuditLogController {
    private final AuditLogService auditLogService;

    public AdminAuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public List<AuditLog> list(
        @RequestParam(required = false) String action,
        @RequestParam(required = false) String actor,
        @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user
    ) {
        CmsPrincipal principal = CmsPrincipal.fromHeader(user);
        principal.requireAny(RoleCode.OPERATOR, RoleCode.SUPER_ADMIN);
        return auditLogService.list(action, actor);
    }
}
