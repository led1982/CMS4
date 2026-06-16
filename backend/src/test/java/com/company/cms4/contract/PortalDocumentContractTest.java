package com.company.cms4.contract;

import com.company.cms4.repository.AttachmentRepository;
import com.company.cms4.repository.DocumentRepository;
import com.company.cms4.support.Cms4IntegrationTestBase;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PortalDocumentContractTest extends Cms4IntegrationTestBase {
    @Test
    void portalDocumentDetailAndAttachmentDownloadMatchContract() throws Exception {
        mockMvc.perform(get("/api/portal/documents/{documentId}", DocumentRepository.DOC_SECURITY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PUBLISHED"))
            .andExpect(jsonPath("$.tableOfContents[0].title").value("보안 정책 업데이트"))
            .andExpect(jsonPath("$.attachments[0].id").value(AttachmentRepository.ATTACHMENT_SECURITY));

        mockMvc.perform(get("/api/portal/attachments/{attachmentId}/download", AttachmentRepository.ATTACHMENT_SECURITY))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Disposition", containsString("security-awareness.pdf")));
    }
}
