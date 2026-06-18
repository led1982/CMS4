package com.company.cms4.integration;

import com.company.cms4.support.Cms4IntegrationTestBase;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SearchPerformanceSmokeTest extends Cms4IntegrationTestBase {
    @Test
    void commonPortalSearchCompletesWithinSmokeBudget() throws Exception {
        long started = System.nanoTime();
        mockMvc.perform(get("/api/portal/search").param("q", "보안"))
            .andExpect(status().isOk());
        long elapsedMillis = (System.nanoTime() - started) / 1_000_000;
        assertThat(elapsedMillis).isLessThan(2_000);
    }
}
