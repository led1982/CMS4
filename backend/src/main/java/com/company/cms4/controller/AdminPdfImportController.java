package com.company.cms4.controller;

import com.company.cms4.dto.DocumentDtos.PdfImportJob;
import com.company.cms4.security.CmsPrincipal;
import com.company.cms4.security.SecurityConfig;
import com.company.cms4.service.PdfImportService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/pdf-imports")
public class AdminPdfImportController {
    private final PdfImportService pdfImportService;

    public AdminPdfImportController(PdfImportService pdfImportService) {
        this.pdfImportService = pdfImportService;
    }

    @GetMapping
    public List<PdfImportJob> list(@RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user) {
        return pdfImportService.list(CmsPrincipal.fromHeader(user));
    }

    @PostMapping
    public PdfImportJob importPdf(
        @RequestParam String folderId,
        @RequestParam("file") MultipartFile file,
        @RequestHeader(value = SecurityConfig.USER_HEADER, defaultValue = "employee") String user
    ) {
        return pdfImportService.importPdf(folderId, file, CmsPrincipal.fromHeader(user));
    }
}
