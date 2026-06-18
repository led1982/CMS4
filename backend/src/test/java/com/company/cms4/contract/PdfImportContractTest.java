package com.company.cms4.contract;

import com.company.cms4.repository.FolderRepository;
import com.company.cms4.support.Cms4IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PdfImportContractTest extends Cms4IntegrationTestBase {
    @Test
    void pdfImportSuccessAndOcrExcludedFailureMatchContract() throws Exception {
        var pdf = new MockMultipartFile("file", "release-guide.pdf", "application/pdf", "pdf text".getBytes());
        mockMvc.perform(multipart("/api/admin/pdf-imports")
                .file(pdf)
                .param("folderId", FolderRepository.FOLDER_OPS)
                .header("X-CMS-User", "content-manager"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("SUCCEEDED"));

        var imagePdf = new MockMultipartFile("file", "image-only.pdf", "application/pdf", "image".getBytes());
        mockMvc.perform(multipart("/api/admin/pdf-imports")
                .file(imagePdf)
                .param("folderId", FolderRepository.FOLDER_OPS)
                .header("X-CMS-User", "content-manager"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("FAILED"));
    }
}
