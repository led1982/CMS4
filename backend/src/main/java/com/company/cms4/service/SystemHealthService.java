package com.company.cms4.service;

import com.company.cms4.dto.DocumentDtos.SystemHealthResponse;
import com.company.cms4.entity.Cms4Enums.RoleCode;
import com.company.cms4.security.CmsPrincipal;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class SystemHealthService {
    private final SearchIndexService searchIndexService;

    public SystemHealthService(SearchIndexService searchIndexService) {
        this.searchIndexService = searchIndexService;
    }

    public SystemHealthResponse health(CmsPrincipal principal) {
        principal.requireAny(RoleCode.OPERATOR, RoleCode.SUPER_ADMIN);
        var index = searchIndexService.status();
        return new SystemHealthResponse(
            "NORMAL",
            "NORMAL",
            "NORMAL",
            index.status(),
            index.errors() == 0 ? "NONE" : "CHECK_SEARCH_INDEX",
            Instant.now()
        );
    }
}
