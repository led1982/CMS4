package com.company.cms4.controller;

import com.company.cms4.dto.DocumentDtos.AttachmentSummary;
import com.company.cms4.security.CmsPrincipal;
import com.company.cms4.security.SecurityConfig;
import com.company.cms4.service.AttachmentService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin")
public class AdminAttachmentController {
    private final AttachmentService attachmentService;

    public AdminAttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @GetMapping("/attachments")
    public List<AttachmentSummary> listAll(@RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        return attachmentService.listAll(CmsPrincipal.fromHeader(user));
    }

    @GetMapping("/documents/{documentId}/attachments")
    public List<AttachmentSummary> list(@PathVariable String documentId, @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        return attachmentService.list(documentId, CmsPrincipal.fromHeader(user));
    }

    @PostMapping("/documents/{documentId}/attachments")
    public AttachmentSummary upload(
        @PathVariable String documentId,
        @RequestParam("file") MultipartFile file,
        @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user
    ) {
        return attachmentService.upload(documentId, file, CmsPrincipal.fromHeader(user));
    }

    @DeleteMapping("/attachments/{attachmentId}")
    public ResponseEntity<Void> delete(@PathVariable String attachmentId, @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        attachmentService.delete(attachmentId, CmsPrincipal.fromHeader(user));
        return ResponseEntity.noContent().build();
    }
}
