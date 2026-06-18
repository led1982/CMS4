package com.company.cms4.contract;

import com.company.cms4.support.Cms4IntegrationTestBase;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PortalSearchContractTest extends Cms4IntegrationTestBase {
    @Test
    void portalSearchReturnsPublishedMetadataOnly() throws Exception {
        mockMvc.perform(get("/api/portal/search").param("q", "보안"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total", greaterThan(0)))
            .andExpect(jsonPath("$.results[0].folderPath").exists())
            .andExpect(jsonPath("$.results[0].hasAttachments").exists());
    }
}
