package com.company.cms4.controller;

import com.company.cms4.dto.FolderDtos.FolderChildrenResponse;
import com.company.cms4.dto.FolderDtos.FolderNode;
import com.company.cms4.dto.SearchDtos.SearchResponse;
import com.company.cms4.service.PortalDocumentService;
import com.company.cms4.service.PortalFolderService;
import com.company.cms4.service.PortalSearchService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal")
public class PortalController {
    private final PortalFolderService portalFolderService;
    private final PortalDocumentService portalDocumentService;
    private final PortalSearchService portalSearchService;

    public PortalController(PortalFolderService portalFolderService, PortalDocumentService portalDocumentService, PortalSearchService portalSearchService) {
        this.portalFolderService = portalFolderService;
        this.portalDocumentService = portalDocumentService;
        this.portalSearchService = portalSearchService;
    }

    @GetMapping("/folders")
    public List<FolderNode> folders() {
        return portalFolderService.rootTree();
    }

    @GetMapping("/folders/{folderId}/children")
    public FolderChildrenResponse children(@PathVariable String folderId) {
        return portalFolderService.children(folderId);
    }

    @GetMapping("/documents/{documentId}")
    public com.company.cms4.dto.DocumentDtos.DocumentDetail document(@PathVariable String documentId) {
        return portalDocumentService.detail(documentId);
    }

    @GetMapping("/attachments/{attachmentId}/download")
    public ResponseEntity<byte[]> download(@PathVariable String attachmentId) {
        var payload = portalDocumentService.download(attachmentId);
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(payload.mimeType()))
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(payload.filename(), StandardCharsets.UTF_8).build().toString())
            .body(payload.bytes());
    }

    @GetMapping("/search")
    public SearchResponse search(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "relevance") String sort) {
        return portalSearchService.search(q, sort);
    }
}
