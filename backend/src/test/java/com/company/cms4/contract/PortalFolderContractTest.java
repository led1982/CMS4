package com.company.cms4.contract;

import com.company.cms4.repository.FolderRepository;
import com.company.cms4.support.Cms4IntegrationTestBase;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PortalFolderContractTest extends Cms4IntegrationTestBase {
    @Test
    void portalFoldersExposeOnlyPublishedTreeAndChildren() throws Exception {
        mockMvc.perform(get("/api/portal/folders"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", not(empty())))
            .andExpect(jsonPath("$[0].folder.published").value(true));

        mockMvc.perform(get("/api/portal/folders/{folderId}/children", FolderRepository.FOLDER_HR))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.folder.id").value(FolderRepository.FOLDER_HR))
            .andExpect(jsonPath("$.documents", not(empty())));
    }
}
