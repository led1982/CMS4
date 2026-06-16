package com.company.cms4.integration;

import com.company.cms4.repository.FolderRepository;
import com.company.cms4.support.Cms4IntegrationTestBase;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SearchIndexIntegrationTest extends Cms4IntegrationTestBase {
    @Test
    void publishedDocumentsEnterPortalSearchOnlyAfterPublish() throws Exception {
        var created = mockMvc.perform(persona(post("/api/admin/documents"), "content-manager")
                .content(json(Map.of(
                    "folderId", FolderRepository.FOLDER_OPS,
                    "title", "색인 검증 문서",
                    "summary", "search-index-test",
                    "bodyMarkdown", "# 색인 검증 문서\n\nunique-index-token"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/portal/search").param("q", "unique-index-token"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(0));

        mockMvc.perform(persona(post("/api/admin/documents/{documentId}/publish", id), "content-manager")
                .content(json(Map.of("reason", "index"))))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/portal/search").param("q", "unique-index-token"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total", greaterThan(0)));
    }
}
