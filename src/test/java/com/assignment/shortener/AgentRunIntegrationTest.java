package com.assignment.shortener;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AgentRunIntegrationTest {
    @Autowired
    MockMvc mvc;

    @Test
    void createsPersistedPlanWithApprovalGates() throws Exception {
        mvc.perform(post("/api/v1/engineering-runs")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"requirement\":\"Build a scalable URL shortener\",\"requestedBy\":\"candidate\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WAITING_APPROVAL"))
                .andExpect(jsonPath("$.tasks.length()").value(5))
                .andExpect(jsonPath("$.tasks[?(@.risk == 'HIGH')]").exists());
    }

    @Test
    void listsRunsAndTasks() throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/engineering-runs")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"requirement\":\"Review the run inspection workflow\",\"requestedBy\":\"candidate\"}"))
                .andExpect(status().isOk())
                .andReturn();

        String runId = JsonPath.read(result.getResponse().getContentAsString(), "$.runId");

        mvc.perform(get("/api/v1/engineering-runs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].runId").exists());

        mvc.perform(get("/api/v1/engineering-runs/{runId}/tasks", runId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].taskId").exists());
    }
}
