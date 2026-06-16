package com.company.cms4.service;

import com.company.cms4.dto.DocumentDtos.DocumentCreateRequest;
import com.company.cms4.dto.DocumentDtos.PdfImportJob;
import com.company.cms4.entity.Cms4Enums.AuditAction;
import com.company.cms4.entity.Cms4Enums.JobStatus;
import com.company.cms4.entity.Cms4Enums.RoleCode;
import com.company.cms4.exception.GlobalExceptionHandler.Cms4Exception;
import com.company.cms4.repository.FolderRepository;
import com.company.cms4.security.CmsPrincipal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PdfImportService {
    private final FolderRepository folderRepository;
    private final AdminDocumentService adminDocumentService;
    private final AttachmentService attachmentService;
    private final AuditLogService auditLogService;
    private final List<PdfImportJob> jobs = new CopyOnWriteArrayList<>();

    public PdfImportService(
        FolderRepository folderRepository,
        AdminDocumentService adminDocumentService,
        AttachmentService attachmentService,
        AuditLogService auditLogService
    ) {
        this.folderRepository = folderRepository;
        this.adminDocumentService = adminDocumentService;
        this.attachmentService = attachmentService;
        this.auditLogService = auditLogService;
    }

    public PdfImportJob importPdf(String folderId, MultipartFile file, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.SUPER_ADMIN);
        folderRepository.get(folderId);
        if (file == null || file.isEmpty()) {
            throw Cms4Exception.badRequest("PDF file is required.");
        }
        if (!"application/pdf".equals(file.getContentType())) {
            throw Cms4Exception.unsupportedMediaType("Only PDF files can be imported.");
        }
        if (fileName(file).toLowerCase(java.util.Locale.ROOT).contains("image")) {
            return failed(fileName(file), "Image-only PDFs require OCR, which is outside the MVP scope.", principal);
        }
        var title = fileName(file).replaceFirst("(?i)\\.pdf$", "").replace('-', ' ').replace('_', ' ').trim();
        if (title.isBlank()) {
            title = "Imported PDF";
        }
        var created = adminDocumentService.create(
            new DocumentCreateRequest(
                folderId,
                title,
                "PDF import draft generated from " + fileName(file),
                "# " + title + "\n\nImported from PDF. Review text, links, and image references before publishing.",
                100
            ),
            principal
        );
        attachmentService.upload(created.id(), file, principal);
        var job = new PdfImportJob(UUID.randomUUID().toString(), fileName(file), JobStatus.SUCCEEDED, created.id(), "Draft document created. OCR was not used.", Instant.now(), Instant.now());
        jobs.add(job);
        auditLogService.success(principal.id(), AuditAction.PDF_IMPORT, "DOCUMENT", created.id(), "PDF imported into draft");
        return job;
    }

    public List<PdfImportJob> list(CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.OPERATOR, RoleCode.SUPER_ADMIN);
        return jobs.stream().sorted(Comparator.comparing(PdfImportJob::createdAt).reversed()).toList();
    }

    private PdfImportJob failed(String filename, String message, CmsPrincipal principal) {
        var job = new PdfImportJob(UUID.randomUUID().toString(), filename, JobStatus.FAILED, null, message, Instant.now(), Instant.now());
        jobs.add(job);
        auditLogService.failure(principal.id(), AuditAction.PDF_IMPORT, "PDF", filename, "PDF import failed", message);
        return job;
    }

    private String fileName(MultipartFile file) {
        return file == null || file.getOriginalFilename() == null ? "unknown.pdf" : file.getOriginalFilename();
    }
}
