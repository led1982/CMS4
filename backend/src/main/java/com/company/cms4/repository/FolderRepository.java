package com.company.cms4.repository;

import com.company.cms4.entity.AuditableEntity;
import com.company.cms4.exception.GlobalExceptionHandler.Cms4Exception;
import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class FolderRepository {
    public static final String FOLDER_OPS = "folder-ops";
    public static final String FOLDER_DEPLOY = "folder-deploy";
    public static final String FOLDER_DEV = "folder-dev";
    public static final String FOLDER_API = "folder-api";
    public static final String FOLDER_HR = "folder-hr";
    public static final String FOLDER_PRIVATE = "folder-private";

    private final Map<String, Folder> folders = new ConcurrentHashMap<>();

    @PostConstruct
    void seed() {
        save(new Folder(FOLDER_OPS, null, "업무 가이드", "ops-guides", "운영과 업무 절차 문서", 10, "/업무 가이드", 0, true, "seed"));
        save(new Folder(FOLDER_DEPLOY, FOLDER_OPS, "배포", "deploy", "배포 절차와 장애 대응", 10, "/업무 가이드/배포", 1, true, "seed"));
        save(new Folder(FOLDER_DEV, null, "개발 문서", "engineering", "개발 표준과 API 문서", 20, "/개발 문서", 0, true, "seed"));
        save(new Folder(FOLDER_API, FOLDER_DEV, "API", "api", "서비스 API 계약", 10, "/개발 문서/API", 1, true, "seed"));
        save(new Folder(FOLDER_HR, null, "인사/총무", "hr-general", "인사, 총무, 보안 공지", 30, "/인사/총무", 0, true, "seed"));
        save(new Folder(FOLDER_PRIVATE, null, "비공개 준비 문서", "private-drafts", "포털에 노출되지 않는 준비 영역", 90, "/비공개 준비 문서", 0, false, "seed"));
    }

    public Folder save(Folder folder) {
        folders.put(folder.getId(), folder);
        return folder;
    }

    public Folder get(String id) {
        var folder = folders.get(id);
        if (folder == null || folder.isDeleted()) {
            throw Cms4Exception.notFound("Folder was not found.");
        }
        return folder;
    }

    public List<Folder> list() {
        return folders.values().stream()
            .filter(folder -> !folder.isDeleted())
            .sorted(Comparator.comparing(Folder::getDepth).thenComparing(Folder::getSortOrder).thenComparing(Folder::getName))
            .toList();
    }

    public List<Folder> childrenOf(String parentId) {
        return folders.values().stream()
            .filter(folder -> !folder.isDeleted())
            .filter(folder -> parentId == null ? folder.getParentId() == null : parentId.equals(folder.getParentId()))
            .sorted(Comparator.comparing(Folder::getSortOrder).thenComparing(Folder::getName))
            .toList();
    }

    public List<Folder> publishedChildrenOf(String parentId) {
        return childrenOf(parentId).stream().filter(Folder::isPublished).toList();
    }

    public boolean isDescendant(String possibleDescendantId, String ancestorId) {
        String cursor = possibleDescendantId;
        while (cursor != null) {
            if (cursor.equals(ancestorId)) {
                return true;
            }
            var folder = folders.get(cursor);
            cursor = folder == null ? null : folder.getParentId();
        }
        return false;
    }

    public void rebuildPath(Folder folder) {
        if (folder.getParentId() == null) {
            folder.setDepth(0);
            folder.setPath("/" + folder.getName());
            return;
        }
        Folder parent = get(folder.getParentId());
        folder.setDepth(parent.getDepth() + 1);
        folder.setPath(parent.getPath() + "/" + folder.getName());
    }

    public List<Folder> breadcrumb(String folderId) {
        var items = new java.util.ArrayList<Folder>();
        String cursor = folderId;
        while (cursor != null) {
            Folder folder = get(cursor);
            items.add(folder);
            cursor = folder.getParentId();
        }
        java.util.Collections.reverse(items);
        return items;
    }

    public static class Folder extends AuditableEntity {
        private String parentId;
        private String name;
        private String slug;
        private String description;
        private int sortOrder;
        private String path;
        private int depth;
        private boolean published;
        private boolean deleted;

        public Folder(String parentId, String name, String slug, String description, int sortOrder, String actor) {
            super(actor);
            this.parentId = parentId;
            this.name = name;
            this.slug = slug;
            this.description = description;
            this.sortOrder = sortOrder;
            this.path = "";
            this.published = false;
        }

        public Folder(String id, String parentId, String name, String slug, String description, int sortOrder, String path, int depth, boolean published, String actor) {
            super(id, Instant.now(), actor, Instant.now(), actor);
            this.parentId = parentId;
            this.name = name;
            this.slug = slug;
            this.description = description;
            this.sortOrder = sortOrder;
            this.path = path;
            this.depth = depth;
            this.published = published;
        }

        public String getParentId() {
            return parentId;
        }

        public void setParentId(String parentId) {
            this.parentId = parentId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getSlug() {
            return slug;
        }

        public void setSlug(String slug) {
            this.slug = slug;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public int getSortOrder() {
            return sortOrder;
        }

        public void setSortOrder(int sortOrder) {
            this.sortOrder = sortOrder;
        }

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }

        public int getDepth() {
            return depth;
        }

        public void setDepth(int depth) {
            this.depth = depth;
        }

        public boolean isPublished() {
            return published;
        }

        public void setPublished(boolean published) {
            this.published = published;
        }

        public boolean isDeleted() {
            return deleted;
        }

        public void setDeleted(boolean deleted) {
            this.deleted = deleted;
        }
    }
}
