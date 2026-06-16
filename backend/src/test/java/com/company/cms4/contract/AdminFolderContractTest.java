package com.company.cms4.contract;

import com.company.cms4.repository.FolderRepository;
import com.company.cms4.support.Cms4IntegrationTestBase;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminFolderContractTest extends Cms4IntegrationTestBase {
    @Test
    void adminFolderTreeCreateAndCyclePreventionMatchContract() throws Exception {
        mockMvc.perform(persona(get("/api/admin/folders"), "content-manager"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", not(empty())));

        mockMvc.perform(persona(post("/api/admin/folders"), "content-manager")
                .content(json(Map.of("parentId", FolderRepository.FOLDER_OPS, "name", "릴리스 노트", "published", true))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.parentId").value(FolderRepository.FOLDER_OPS));

        mockMvc.perform(persona(post("/api/admin/folders/{folderId}/move", FolderRepository.FOLDER_OPS), "content-manager")
                .content(json(Map.of("parentId", FolderRepository.FOLDER_DEPLOY))))
            .andExpect(status().isConflict());
    }
}
