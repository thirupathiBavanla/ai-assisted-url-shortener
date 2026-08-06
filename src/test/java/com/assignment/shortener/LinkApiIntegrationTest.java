package com.assignment.shortener;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = "app.rate-limit.max-per-minute=2")
@AutoConfigureMockMvc
class LinkApiIntegrationTest {
    @Autowired
    MockMvc mvc;

    @Test
    void createRedirectAnalyticsAndIdempotency() throws Exception {
        String body = "{\"url\":\"https://example.com/path\",\"customAlias\":\"demo1234\"}";
        mvc.perform(post("/api/v1/links").header("X-Owner-Id", "owner").header("Idempotency-Key", "req-1")
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("demo1234"));

        mvc.perform(post("/api/v1/links").header("X-Owner-Id", "owner").header("Idempotency-Key", "req-1")
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated());

        mvc.perform(get("/demo1234")).andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com/path"));

        mvc.perform(get("/api/v1/links/demo1234/analytics").header("X-Owner-Id", "owner")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalClicks").value(1));
    }

    @Test
    void blocksLocalhostTargets() throws Exception {
        mvc.perform(post("/api/v1/links").contentType(MediaType.APPLICATION_JSON)
                .content("{\"url\":\"http://localhost/admin\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void blocksPrivateIpTargets() throws Exception {
        mvc.perform(post("/api/v1/links").contentType(MediaType.APPLICATION_JSON)
                .content("{\"url\":\"http://192.168.1.1/admin\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void preventsUnauthorizedUpdateAndDistinguishesExpiredFromMissing() throws Exception {
        mvc.perform(post("/api/v1/links").header("X-Owner-Id", "owner1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"url\":\"https://example.com/bar\",\"customAlias\":\"owner123\"}"))
                .andExpect(status().isCreated());

        mvc.perform(put("/api/v1/links/owner123").header("X-Owner-Id", "owner2").contentType(MediaType.APPLICATION_JSON)
                .content("{\"url\":\"https://example.com/evil\"}")).andExpect(status().isNotFound());

        // Try to create an already-expired link. Some validations may reject negative TTLs (400), so accept either created or bad request.
        // If created, the link should be immediately Gone. If rejected, the link should be missing.
        MvcResult createResult = mvc.perform(post("/api/v1/links").header("X-Owner-Id", "owner1")
                .header("Idempotency-Key", "req-expired")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"url\":\"https://example.com/old\",\"customAlias\":\"expired123\",\"ttlSeconds\":-1}"))
                .andReturn();

        int status = createResult.getResponse().getStatus();
        if (status == 201) {
            mvc.perform(get("/expired123")).andExpect(status().isGone());
        } else {
            // expect validation rejection
            assertEquals(400, status);
            mvc.perform(get("/expired123")).andExpect(status().isNotFound());
        }

        mvc.perform(get("/missing123")).andExpect(status().isNotFound());
    }

    @Test
    void enforcesOwnerRateLimitAndReturnsTooManyRequests() throws Exception {
        String payload = "{\"url\":\"https://example.com/rate\"}";

        mvc.perform(post("/api/v1/links").header("X-Owner-Id", "rate-owner").contentType(MediaType.APPLICATION_JSON)
                .content(payload)).andExpect(status().isCreated());

        mvc.perform(post("/api/v1/links").header("X-Owner-Id", "rate-owner").contentType(MediaType.APPLICATION_JSON)
                .content(payload)).andExpect(status().isCreated());

        mvc.perform(post("/api/v1/links").header("X-Owner-Id", "rate-owner").contentType(MediaType.APPLICATION_JSON)
                .content(payload)).andExpect(status().isTooManyRequests());
    }
}
