package com.company.cms4.integration;

import com.company.cms4.support.Cms4IntegrationTestBase;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminAuthorizationIntegrationTest extends Cms4IntegrationTestBase {
    @Test
    void adminApisRequireAdminRoles() throws Exception {
        mockMvc.perform(persona(get("/api/admin/documents"), "employee"))
            .andExpect(status().isForbidden());

        mockMvc.perform(persona(get("/api/admin/documents"), "content-manager"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", not(empty())));
    }
}
