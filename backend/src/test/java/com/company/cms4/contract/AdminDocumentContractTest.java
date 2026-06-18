package com.company.cms4.contract;

import com.company.cms4.repository.FolderRepository;
import com.company.cms4.support.Cms4IntegrationTestBase;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminDocumentContractTest extends Cms4IntegrationTestBase {
    @Test
    void adminDocumentCrudPublishUnpublishAndDeleteMatchContract() throws Exception {
        var created = mockMvc.perform(persona(post("/api/admin/documents"), "content-manager")
                .content(json(Map.of(
                    "folderId", FolderRepository.FOLDER_OPS,
                    "title", "릴리스 체크리스트",
                    "summary", "릴리스 전 점검",
                    "bodyMarkdown", "# 릴리스 체크리스트\n\n- 테스트\n- 백업"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("DRAFT"))
            .andReturn();

        String documentId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(persona(post("/api/admin/documents/{documentId}/publish", documentId), "content-manager")
                .content(json(Map.of("reason", "ready"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PUBLISHED"));

        mockMvc.perform(persona(post("/api/admin/documents/{documentId}/unpublish", documentId), "content-manager")
                .content(json(Map.of("reason", "needs update"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UNPUBLISHED"));

        mockMvc.perform(persona(delete("/api/admin/documents/{documentId}", documentId), "content-manager"))
            .andExpect(status().isNoContent());
    }
}
