package com.company.cms4.integration;

import com.company.cms4.repository.DocumentRepository;
import com.company.cms4.support.Cms4IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FilePolicyIntegrationTest extends Cms4IntegrationTestBase {
    @Test
    void filePolicyRejectsOversizedAndUnsupportedAttachments() throws Exception {
        var oversized = new MockMultipartFile("file", "large.pdf", "application/pdf", new byte[10 * 1024 * 1024 + 1]);
        mockMvc.perform(multipart("/api/admin/documents/{documentId}/attachments", DocumentRepository.DOC_SECURITY)
                .file(oversized)
                .header("X-CMS-User", "content-manager"))
            .andExpect(status().isPayloadTooLarge());

        var unsupported = new MockMultipartFile("file", "script.sh", "application/x-sh", "echo bad".getBytes());
        mockMvc.perform(multipart("/api/admin/documents/{documentId}/attachments", DocumentRepository.DOC_SECURITY)
                .file(unsupported)
                .header("X-CMS-User", "content-manager"))
            .andExpect(status().isUnsupportedMediaType());
    }
}
