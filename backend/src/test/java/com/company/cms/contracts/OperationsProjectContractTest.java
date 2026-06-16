package com.company.cms.contracts;

import com.company.cms.support.IntegrationTestBase;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OperationsProjectContractTest extends IntegrationTestBase {
    @Test
    void operationsContractRoutesExposeHealthBackupAssetsAndDeployments() throws Exception {
        mockMvc.perform(persona(get("/api/health/live"), "employee"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success", equalTo(true)))
            .andExpect(jsonPath("$.data.status", equalTo("UP")));

        mockMvc.perform(persona(get("/api/admin/health/detail"), "operator"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.components", not(empty())));

        mockMvc.perform(persona(post("/api/admin/backups"), "operator")
                .content(json(Map.of("targetScope", "DATABASE_AND_FILE_STORAGE", "reason", "contract test"))))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.data.status", equalTo("SUCCESS")));

        mockMvc.perform(persona(post("/api/admin/software-assets"), "operator")
                .content(json(Map.of("name", "Contract Library", "version", "1.0.0", "license", "MIT", "usageScope", "test", "supportType", "OPEN_SOURCE"))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.name", equalTo("Contract Library")));
    }

    @Test
    void projectContractRoutesSupportChangeRequestWorkflowGate() throws Exception {
        var created = mockMvc.perform(persona(post("/api/admin/change-requests"), "pm")
                .content(json(Map.of("targetType", "REQUIREMENT", "targetId", "FR-001", "reason", "Clarify scope", "expectedEffect", "More precise validation"))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.status", equalTo("REQUESTED")))
            .andReturn();
        String id = objectMapper.readTree(created.getResponse().getContentAsString()).get("data").get("id").asText();

        mockMvc.perform(persona(post("/api/admin/change-requests/{id}/impact-analysis", id), "pm")
                .content(json(Map.of("impactScope", "none", "impactSchedule", "none", "impactStaffing", "none", "impactDeliverable", "traceability updated"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success", equalTo(true)));

        mockMvc.perform(persona(post("/api/admin/change-requests/{id}/decision", id), "pm")
                .content(json(Map.of("decision", "APPROVED", "reason", "Approved for test"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success", equalTo(true)));
    }
}
