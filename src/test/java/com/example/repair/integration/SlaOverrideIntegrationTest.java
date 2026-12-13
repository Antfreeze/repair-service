package com.example.repair.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "repair.sla.urgent=4h")
class SlaOverrideIntegrationTest {

    @Autowired
    private WebApplicationContext applicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(applicationContext).build();
    }

    @Test
    void urgentSlaCanBeOverriddenInConfiguration() throws Exception {
        MvcResult result = mockMvc.perform(post("/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"deviceName\":\"Phone\",\"issueDescription\":\"Broken\",\"priority\":\"URGENT\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        String receivedAt = JsonPath.read(body, "$.receivedAt");
        String dueAt = JsonPath.read(body, "$.dueAt");

        assertEquals(Duration.ofHours(4), Duration.between(Instant.parse(receivedAt), Instant.parse(dueAt)));
    }

    @Test
    void normalSlaRemainsAtDefaultValue() throws Exception {
        MvcResult result = mockMvc.perform(post("/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"deviceName\":\"Phone\",\"issueDescription\":\"Broken\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        String receivedAt = JsonPath.read(body, "$.receivedAt");
        String dueAt = JsonPath.read(body, "$.dueAt");

        assertEquals(Duration.ofHours(48), Duration.between(Instant.parse(receivedAt), Instant.parse(dueAt)));
    }
}
