package com.company.cms4.integration;

import com.company.cms4.repository.FolderRepository;
import com.company.cms4.support.Cms4IntegrationTestBase;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DocumentStateTransitionIntegrationTest extends Cms4IntegrationTestBase {
    @Test
    void invalidAndValidDocumentTransitionsAreEnforced() throws Exception {
        var created = mockMvc.perform(persona(post("/api/admin/documents"), "content-manager")
                .content(json(Map.of(
                    "folderId", FolderRepository.FOLDER_OPS,
                    "title", "상태 전이 테스트",
                    "summary", "상태",
                    "bodyMarkdown", "# 상태 전이 테스트"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(persona(post("/api/admin/documents/{documentId}/unpublish", id), "content-manager")
                .content(json(Map.of("reason", "invalid"))))
            .andExpect(status().isBadRequest());

        mockMvc.perform(persona(post("/api/admin/documents/{documentId}/publish", id), "content-manager")
                .content(json(Map.of("reason", "valid"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PUBLISHED"));
    }
}
