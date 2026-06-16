package com.company.cms4.contract;

import com.company.cms4.support.Cms4IntegrationTestBase;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminOperationsContractTest extends Cms4IntegrationTestBase {
    @Test
    void operationsHealthSettingsAndBackupsMatchContract() throws Exception {
        mockMvc.perform(persona(get("/api/admin/system/health"), "operator"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.api").value("NORMAL"));

        mockMvc.perform(persona(get("/api/admin/settings"), "admin"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].value", hasItem("********")));

        var backup = mockMvc.perform(persona(post("/api/admin/backups"), "operator")
                .content(json(Map.of("type", "FULL"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("SUCCEEDED"))
            .andReturn();
        String backupId = objectMapper.readTree(backup.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(persona(post("/api/admin/backups/{backupId}/restore", backupId), "operator"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("VERIFIED"));
    }
}
