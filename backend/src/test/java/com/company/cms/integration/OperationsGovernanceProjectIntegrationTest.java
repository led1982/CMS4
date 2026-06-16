package com.company.cms.integration;

import com.company.cms.support.IntegrationTestBase;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OperationsGovernanceProjectIntegrationTest extends IntegrationTestBase {
    @Test
    void operatorsCanCheckHealthAndRunBackups() throws Exception {
        mockMvc.perform(persona(get("/api/ops/health"), "employee"))
            .andExpect(status().isForbidden());

        mockMvc.perform(persona(get("/api/ops/health"), "operator"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status", equalTo("UP")));

        mockMvc.perform(persona(post("/api/ops/backups"), "operator")
                .content(json(Map.of("scope", "FULL", "reason", "smoke"))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.consistencyResult", equalTo("PASSED")));
    }

    @Test
    void administratorsManageSoftwareGovernanceAndDeploymentRecords() throws Exception {
        mockMvc.perform(persona(get("/api/admin/software-assets"), "admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", not(empty())));

        mockMvc.perform(persona(post("/api/admin/deployment-records"), "admin")
                .content(json(Map.of(
                    "environment", "TEST",
                    "sourceCommit", "abc1234",
                    "buildNumber", "build-002",
                    "artifactVersion", "0.1.1",
                    "testResult", "PASSED",
                    "approvalStatus", "APPROVED",
                    "rollbackAvailable", true
                ))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.rollbackAvailable", equalTo(true)));
    }

    @Test
    void projectRegistryAppliesScheduleAndChangeRequestValidation() throws Exception {
        mockMvc.perform(persona(post("/api/admin/project/schedules"), "admin")
                .content(json(Map.of(
                    "title", "잘못된 일정",
                    "owner", "PM",
                    "status", "IN_PROGRESS",
                    "startDate", LocalDate.now().toString(),
                    "endDate", LocalDate.now().minusDays(1).toString()
                ))))
            .andExpect(status().isBadRequest());

        mockMvc.perform(persona(post("/api/admin/project/changes"), "admin")
                .content(json(Map.of(
                    "title", "영향도 없는 승인",
                    "owner", "PM",
                    "status", "APPROVED"
                ))))
            .andExpect(status().isBadRequest());

        mockMvc.perform(persona(get("/api/admin/project/risks"), "admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", not(empty())));
    }
}
