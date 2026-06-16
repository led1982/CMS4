package com.company.cms4.security;

import com.company.cms4.entity.Cms4Enums.RoleCode;
import com.company.cms4.exception.GlobalExceptionHandler.Cms4Exception;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

public record CmsPrincipal(String id, String displayName, String email, Set<RoleCode> roles) {
    public static CmsPrincipal fromHeader(String personaHeader) {
        String persona = personaHeader == null || personaHeader.isBlank() ? "employee" : personaHeader.toLowerCase(Locale.ROOT);
        return switch (persona) {
            case "content-manager", "manager", "author", "editor" -> new CmsPrincipal(
                "content-manager",
                "Content Manager",
                "content.manager@example.com",
                EnumSet.of(RoleCode.USER, RoleCode.CONTENT_MANAGER)
            );
            case "operator" -> new CmsPrincipal("operator", "Operations Manager", "operator@example.com", EnumSet.of(RoleCode.USER, RoleCode.OPERATOR));
            case "super-admin", "superadmin", "admin" -> new CmsPrincipal(
                "super-admin",
                "Super Admin",
                "super.admin@example.com",
                EnumSet.allOf(RoleCode.class)
            );
            default -> new CmsPrincipal("employee", "Portal User", "employee@example.com", EnumSet.of(RoleCode.USER));
        };
    }

    public boolean hasAny(RoleCode... expectedRoles) {
        return Arrays.stream(expectedRoles).anyMatch(roles::contains);
    }

    public void requireAny(RoleCode... expectedRoles) {
        if (!hasAny(expectedRoles)) {
            throw Cms4Exception.forbidden("You do not have permission to access this admin resource.");
        }
    }
}
