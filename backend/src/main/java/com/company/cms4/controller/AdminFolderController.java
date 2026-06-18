package com.company.cms4.controller;

import com.company.cms4.dto.FolderDtos.FolderCreateRequest;
import com.company.cms4.dto.FolderDtos.FolderMoveRequest;
import com.company.cms4.dto.FolderDtos.FolderNode;
import com.company.cms4.dto.FolderDtos.FolderSummary;
import com.company.cms4.dto.FolderDtos.FolderUpdateRequest;
import com.company.cms4.dto.FolderDtos.ReorderRequest;
import com.company.cms4.security.CmsPrincipal;
import com.company.cms4.security.SecurityConfig;
import com.company.cms4.service.AdminFolderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/folders")
public class AdminFolderController {
    private final AdminFolderService adminFolderService;

    public AdminFolderController(AdminFolderService adminFolderService) {
        this.adminFolderService = adminFolderService;
    }

    @GetMapping
    public List<FolderNode> tree(@RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        return adminFolderService.tree(CmsPrincipal.fromHeader(user));
    }

    @PostMapping
    public FolderSummary create(@Valid @RequestBody FolderCreateRequest request, @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        return adminFolderService.create(request, CmsPrincipal.fromHeader(user));
    }

    @PatchMapping("/{folderId}")
    public FolderSummary update(
        @PathVariable String folderId,
        @Valid @RequestBody FolderUpdateRequest request,
        @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user
    ) {
        return adminFolderService.update(folderId, request, CmsPrincipal.fromHeader(user));
    }

    @PostMapping("/{folderId}/move")
    public FolderSummary move(
        @PathVariable String folderId,
        @RequestBody FolderMoveRequest request,
        @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user
    ) {
        return adminFolderService.move(folderId, request, CmsPrincipal.fromHeader(user));
    }

    @PostMapping("/reorder")
    public List<FolderSummary> reorder(@RequestBody ReorderRequest request, @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        return adminFolderService.reorder(request, CmsPrincipal.fromHeader(user));
    }

    @DeleteMapping("/{folderId}")
    public ResponseEntity<Void> delete(@PathVariable String folderId, @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        adminFolderService.delete(folderId, CmsPrincipal.fromHeader(user));
        return ResponseEntity.noContent().build();
    }
}
