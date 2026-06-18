package com.company.cms4.contract;

import com.company.cms4.support.Cms4IntegrationTestBase;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BackupContractTest extends Cms4IntegrationTestBase {
    @Test
    void backupAndRestoreEndpointsMatchContract() throws Exception {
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
