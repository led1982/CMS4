package com.company.cms4.entity;

import java.time.Instant;
import java.util.UUID;

public abstract class AuditableEntity {
    private final String id;
    private final Instant createdAt;
    private final String createdBy;
    private Instant updatedAt;
    private String updatedBy;

    protected AuditableEntity(String createdBy) {
        this(UUID.randomUUID().toString(), Instant.now(), createdBy, Instant.now(), createdBy);
    }

    protected AuditableEntity(String id, Instant createdAt, String createdBy, Instant updatedAt, String updatedBy) {
        this.id = id;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
    }

    public String getId() {
        return id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void touch(String actor) {
        this.updatedAt = Instant.now();
        this.updatedBy = actor;
    }
}
