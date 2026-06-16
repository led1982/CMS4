package com.company.cms4.integration;

import com.company.cms4.repository.FolderRepository;
import com.company.cms4.support.Cms4IntegrationTestBase;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FolderHierarchyIntegrationTest extends Cms4IntegrationTestBase {
    @Test
    void movingFolderUnderDescendantIsRejected() throws Exception {
        mockMvc.perform(persona(post("/api/admin/folders/{folderId}/move", FolderRepository.FOLDER_OPS), "content-manager")
                .content(json(Map.of("parentId", FolderRepository.FOLDER_DEPLOY))))
            .andExpect(status().isConflict());
    }
}
