package com.company.cms4.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public final class FolderDtos {
    private FolderDtos() {
    }

    public record FolderSummary(
        String id,
        String parentId,
        String name,
        String slug,
        String description,
        String path,
        int depth,
        int sortOrder,
        boolean published,
        int documentCount
    ) {
    }

    public record FolderNode(FolderSummary folder, List<FolderNode> children) {
    }

    public record FolderChildrenResponse(
        FolderSummary folder,
        List<FolderSummary> childFolders,
        List<DocumentDtos.DocumentSummary> documents,
        List<FolderSummary> breadcrumb
    ) {
    }

    public record FolderCreateRequest(
        String parentId,
        @NotBlank @Size(max = 120) String name,
        @Size(max = 500) String description,
        Boolean published,
        Integer sortOrder
    ) {
    }

    public record FolderUpdateRequest(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 500) String description,
        Boolean published,
        Integer sortOrder
    ) {
    }

    public record FolderMoveRequest(String parentId) {
    }

    public record SortItem(@NotBlank String id, int sortOrder) {
    }

    public record ReorderRequest(List<SortItem> items) {
    }
}
