package com.company.cms4.integration;

import com.company.cms4.repository.DocumentRepository;
import com.company.cms4.support.Cms4IntegrationTestBase;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PortalVisibilityIntegrationTest extends Cms4IntegrationTestBase {
    @Test
    void unpublishedDocumentsAreHiddenFromDetailAndSearch() throws Exception {
        mockMvc.perform(get("/api/portal/documents/{documentId}", DocumentRepository.DOC_DRAFT))
            .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/portal/search").param("q", "비공개"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.results", empty()));
    }
}
