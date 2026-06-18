package com.company.cms4.entity;

import com.company.cms4.entity.Cms4Enums.RoleCode;
import java.time.Instant;

public final class UserEntities {
    private UserEntities() {
    }

    public record User(
        String id,
        String username,
        String displayName,
        String email,
        boolean active,
        Instant lastLoginAt,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy
    ) {
    }

    public record Role(String id, RoleCode code, String name, String description, boolean system, Instant createdAt) {
    }

    public record UserRole(String userId, String roleId, Instant assignedAt, String assignedBy) {
    }
}
