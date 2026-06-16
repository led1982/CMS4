package com.company.cms4.service;

import com.company.cms4.dto.DocumentDtos.DocumentSummary;
import com.company.cms4.dto.FolderDtos.FolderChildrenResponse;
import com.company.cms4.dto.FolderDtos.FolderNode;
import com.company.cms4.dto.FolderDtos.FolderSummary;
import com.company.cms4.entity.Cms4Enums.DocumentStatus;
import com.company.cms4.exception.GlobalExceptionHandler.Cms4Exception;
import com.company.cms4.repository.AttachmentRepository;
import com.company.cms4.repository.DocumentRepository;
import com.company.cms4.repository.DocumentRepository.Document;
import com.company.cms4.repository.FolderRepository;
import com.company.cms4.repository.FolderRepository.Folder;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PortalFolderService {
    private final FolderRepository folderRepository;
    private final DocumentRepository documentRepository;
    private final AttachmentRepository attachmentRepository;

    public PortalFolderService(FolderRepository folderRepository, DocumentRepository documentRepository, AttachmentRepository attachmentRepository) {
        this.folderRepository = folderRepository;
        this.documentRepository = documentRepository;
        this.attachmentRepository = attachmentRepository;
    }

    public List<FolderNode> rootTree() {
        return folderRepository.publishedChildrenOf(null).stream().map(this::node).toList();
    }

    public FolderChildrenResponse children(String folderId) {
        Folder folder = visibleFolder(folderId);
        var childFolders = folderRepository.publishedChildrenOf(folderId).stream().map(this::summary).toList();
        var documents = documentRepository.listPublishedByFolder(folderId).stream().map(this::summary).toList();
        var breadcrumb = folderRepository.breadcrumb(folderId).stream().filter(Folder::isPublished).map(this::summary).toList();
        return new FolderChildrenResponse(summary(folder), childFolders, documents, breadcrumb);
    }

    public boolean isFolderVisible(String folderId) {
        try {
            visibleFolder(folderId);
            return true;
        } catch (Cms4Exception ex) {
            return false;
        }
    }

    public Folder visibleFolder(String folderId) {
        Folder folder = folderRepository.get(folderId);
        if (!folder.isPublished()) {
            throw Cms4Exception.notFound("Folder was not found.");
        }
        if (folder.getParentId() != null) {
            visibleFolder(folder.getParentId());
        }
        return folder;
    }

    public FolderSummary summary(Folder folder) {
        int documentCount = (int) documentRepository.listPublishedByFolder(folder.getId()).stream()
            .filter(document -> document.getStatus() == DocumentStatus.PUBLISHED)
            .count();
        return new FolderSummary(
            folder.getId(),
            folder.getParentId(),
            folder.getName(),
            folder.getSlug(),
            folder.getDescription(),
            folder.getPath(),
            folder.getDepth(),
            folder.getSortOrder(),
            folder.isPublished(),
            documentCount
        );
    }

    public DocumentSummary summary(Document document) {
        Folder folder = folderRepository.get(document.getFolderId());
        return new DocumentSummary(
            document.getId(),
            document.getFolderId(),
            folder.getPath(),
            document.getTitle(),
            document.getSlug(),
            document.getSummary(),
            document.getStatus(),
            document.getStatus() == DocumentStatus.PUBLISHED,
            !attachmentRepository.listByDocument(document.getId()).isEmpty(),
            document.getSortOrder(),
            document.getCreatedBy(),
            document.getUpdatedAt(),
            document.getPublishedAt()
        );
    }

    private FolderNode node(Folder folder) {
        return new FolderNode(summary(folder), folderRepository.publishedChildrenOf(folder.getId()).stream().map(this::node).toList());
    }
}
