package com.company.cms4.service;

import com.company.cms4.dto.FolderDtos.FolderCreateRequest;
import com.company.cms4.dto.FolderDtos.FolderMoveRequest;
import com.company.cms4.dto.FolderDtos.FolderNode;
import com.company.cms4.dto.FolderDtos.FolderSummary;
import com.company.cms4.dto.FolderDtos.FolderUpdateRequest;
import com.company.cms4.dto.FolderDtos.ReorderRequest;
import com.company.cms4.entity.Cms4Enums.AuditAction;
import com.company.cms4.entity.Cms4Enums.RoleCode;
import com.company.cms4.exception.GlobalExceptionHandler.Cms4Exception;
import com.company.cms4.repository.FolderRepository;
import com.company.cms4.repository.FolderRepository.Folder;
import com.company.cms4.security.CmsPrincipal;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class AdminFolderService {
    private final FolderRepository folderRepository;
    private final PortalFolderService portalFolderService;
    private final AuditLogService auditLogService;

    public AdminFolderService(FolderRepository folderRepository, PortalFolderService portalFolderService, AuditLogService auditLogService) {
        this.folderRepository = folderRepository;
        this.portalFolderService = portalFolderService;
        this.auditLogService = auditLogService;
    }

    public List<FolderNode> tree(CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.OPERATOR, RoleCode.SUPER_ADMIN);
        return folderRepository.childrenOf(null).stream().map(this::node).toList();
    }

    public FolderSummary create(FolderCreateRequest request, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.SUPER_ADMIN);
        if (request.parentId() != null) {
            folderRepository.get(request.parentId());
        }
        var folder = new Folder(
            request.parentId(),
            request.name(),
            slugify(request.name()),
            request.description(),
            request.sortOrder() == null ? 100 : request.sortOrder(),
            principal.id()
        );
        folder.setPublished(Boolean.TRUE.equals(request.published()));
        folderRepository.rebuildPath(folder);
        folderRepository.save(folder);
        auditLogService.success(principal.id(), AuditAction.FOLDER_CREATE, "FOLDER", folder.getId(), "Folder created");
        return portalFolderService.summary(folder);
    }

    public FolderSummary update(String folderId, FolderUpdateRequest request, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.SUPER_ADMIN);
        Folder folder = folderRepository.get(folderId);
        folder.setName(request.name());
        folder.setSlug(slugify(request.name()));
        folder.setDescription(request.description());
        if (request.sortOrder() != null) {
            folder.setSortOrder(request.sortOrder());
        }
        if (request.published() != null) {
            folder.setPublished(request.published());
        }
        folderRepository.rebuildPath(folder);
        folder.touch(principal.id());
        folderRepository.save(folder);
        auditLogService.success(principal.id(), AuditAction.FOLDER_UPDATE, "FOLDER", folderId, "Folder updated");
        return portalFolderService.summary(folder);
    }

    public FolderSummary move(String folderId, FolderMoveRequest request, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.SUPER_ADMIN);
        Folder folder = folderRepository.get(folderId);
        String parentId = request.parentId();
        if (parentId != null) {
            folderRepository.get(parentId);
            if (folderId.equals(parentId) || folderRepository.isDescendant(parentId, folderId)) {
                auditLogService.failure(principal.id(), AuditAction.FOLDER_MOVE, "FOLDER", folderId, "Folder move rejected", "Cycle prevention");
                throw Cms4Exception.conflict("A folder cannot be moved under itself or one of its descendants.");
            }
        }
        folder.setParentId(parentId);
        folderRepository.rebuildPath(folder);
        folder.touch(principal.id());
        folderRepository.save(folder);
        auditLogService.success(principal.id(), AuditAction.FOLDER_MOVE, "FOLDER", folderId, "Folder moved");
        return portalFolderService.summary(folder);
    }

    public void delete(String folderId, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.SUPER_ADMIN);
        Folder folder = folderRepository.get(folderId);
        folder.setDeleted(true);
        folder.touch(principal.id());
        folderRepository.save(folder);
        auditLogService.success(principal.id(), AuditAction.FOLDER_DELETE, "FOLDER", folderId, "Folder logically deleted");
    }

    public List<FolderSummary> reorder(ReorderRequest request, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.SUPER_ADMIN);
        for (var item : request.items()) {
            Folder folder = folderRepository.get(item.id());
            folder.setSortOrder(item.sortOrder());
            folder.touch(principal.id());
            folderRepository.save(folder);
        }
        return folderRepository.list().stream().map(portalFolderService::summary).toList();
    }

    private FolderNode node(Folder folder) {
        return new FolderNode(portalFolderService.summary(folder), folderRepository.childrenOf(folder.getId()).stream().map(this::node).toList());
    }

    private String slugify(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9가-힣]+", "-").replaceAll("^-|-$", "");
    }
}
