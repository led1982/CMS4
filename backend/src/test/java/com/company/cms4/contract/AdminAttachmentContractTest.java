package com.company.cms4.contract;

import com.company.cms4.repository.DocumentRepository;
import com.company.cms4.support.Cms4IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminAttachmentContractTest extends Cms4IntegrationTestBase {
    @Test
    void attachmentUploadListAndPolicyMatchContract() throws Exception {
        var file = new MockMultipartFile("file", "guide.txt", "text/plain", "hello".getBytes());

        mockMvc.perform(multipart("/api/admin/documents/{documentId}/attachments", DocumentRepository.DOC_SECURITY)
                .file(file)
                .header("X-CMS-User", "content-manager"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.originalFilename").value("guide.txt"));

        mockMvc.perform(persona(get("/api/admin/documents/{documentId}/attachments", DocumentRepository.DOC_SECURITY), "content-manager"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", not(empty())));
    }
}
