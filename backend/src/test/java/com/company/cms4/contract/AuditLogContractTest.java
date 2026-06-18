package com.company.cms4.contract;

import com.company.cms4.repository.FolderRepository;
import com.company.cms4.support.Cms4IntegrationTestBase;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuditLogContractTest extends Cms4IntegrationTestBase {
    @Test
    void auditLogsCanBeQueriedByOperators() throws Exception {
        mockMvc.perform(persona(post("/api/admin/folders"), "content-manager")
                .content(json(Map.of("parentId", FolderRepository.FOLDER_DEV, "name", "감사 테스트", "published", false))))
            .andExpect(status().isOk());

        mockMvc.perform(persona(get("/api/admin/audit-logs").param("action", "FOLDER_CREATE"), "operator"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", not(empty())))
            .andExpect(jsonPath("$[0].action").value("FOLDER_CREATE"));
    }
}
