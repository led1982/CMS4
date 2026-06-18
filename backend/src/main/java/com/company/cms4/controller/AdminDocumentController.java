package com.company.cms4.controller;

import com.company.cms4.dto.DocumentDtos.DocumentCreateRequest;
import com.company.cms4.dto.DocumentDtos.DocumentDetail;
import com.company.cms4.dto.DocumentDtos.DocumentMoveRequest;
import com.company.cms4.dto.DocumentDtos.DocumentStatusChangeRequest;
import com.company.cms4.dto.DocumentDtos.DocumentSummary;
import com.company.cms4.dto.DocumentDtos.DocumentUpdateRequest;
import com.company.cms4.dto.DocumentDtos.ReorderRequest;
import com.company.cms4.security.CmsPrincipal;
import com.company.cms4.security.SecurityConfig;
import com.company.cms4.service.AdminDocumentService;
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
@RequestMapping("/api/admin/documents")
public class AdminDocumentController {
    private final AdminDocumentService adminDocumentService;

    public AdminDocumentController(AdminDocumentService adminDocumentService) {
        this.adminDocumentService = adminDocumentService;
    }

    @GetMapping
    public List<DocumentSummary> list(@RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        return adminDocumentService.list(CmsPrincipal.fromHeader(user));
    }

    @GetMapping("/{documentId}")
    public DocumentDetail get(@PathVariable String documentId, @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        return adminDocumentService.get(documentId, CmsPrincipal.fromHeader(user));
    }

    @PostMapping
    public DocumentSummary create(@Valid @RequestBody DocumentCreateRequest request, @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        return adminDocumentService.create(request, CmsPrincipal.fromHeader(user));
    }

    @PatchMapping("/{documentId}")
    public DocumentSummary update(
        @PathVariable String documentId,
        @Valid @RequestBody DocumentUpdateRequest request,
        @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user
    ) {
        return adminDocumentService.update(documentId, request, CmsPrincipal.fromHeader(user));
    }

    @PostMapping("/{documentId}/publish")
    public DocumentSummary publish(
        @PathVariable String documentId,
        @RequestBody(required = false) DocumentStatusChangeRequest request,
        @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user
    ) {
        return adminDocumentService.publish(documentId, request, CmsPrincipal.fromHeader(user));
    }

    @PostMapping("/{documentId}/unpublish")
    public DocumentSummary unpublish(
        @PathVariable String documentId,
        @RequestBody(required = false) DocumentStatusChangeRequest request,
        @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user
    ) {
        return adminDocumentService.unpublish(documentId, request, CmsPrincipal.fromHeader(user));
    }

    @PostMapping("/{documentId}/move")
    public DocumentSummary move(
        @PathVariable String documentId,
        @RequestBody DocumentMoveRequest request,
        @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user
    ) {
        return adminDocumentService.move(documentId, request, CmsPrincipal.fromHeader(user));
    }

    @PostMapping("/reorder")
    public List<DocumentSummary> reorder(@RequestBody ReorderRequest request, @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        return adminDocumentService.reorder(request, CmsPrincipal.fromHeader(user));
    }

    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> delete(@PathVariable String documentId, @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        adminDocumentService.delete(documentId, CmsPrincipal.fromHeader(user));
        return ResponseEntity.noContent().build();
    }
}
