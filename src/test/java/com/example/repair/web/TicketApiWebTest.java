package com.example.repair.web;

import com.example.repair.application.TechnicianRepository;
import com.example.repair.application.TicketService;
import com.example.repair.domain.RepairTicket;
import com.example.repair.domain.Technician;
import com.example.repair.domain.TicketPriority;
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

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class TicketApiWebTest {

    @Autowired
    private WebApplicationContext applicationContext;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private TechnicianRepository technicianRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(applicationContext).build();
    }

    @Test
    void createReturns201AndLocation() throws Exception {
        String request = """
                {"deviceName":"Test phone","issueDescription":"Broken screen","priority":"URGENT"}
                """;

        MvcResult result = mockMvc.perform(post("/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("RECEIVED"))
                .andExpect(jsonPath("$.priority").value("URGENT"))
                .andExpect(jsonPath("$.dueAt").exists())
                .andReturn();

        Integer id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        String location = result.getResponse().getHeader("Location");
        assertTrue(location.endsWith("/tickets/" + id));
    }

    @Test
    void changesStatusSuccessfully() throws Exception {
        RepairTicket ticket = ticketService.create("Test laptop", "No power", TicketPriority.NORMAL);
        Technician technician = technicianRepository.findAll().get(0);

        mockMvc.perform(patch("/tickets/{id}/status", ticket.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\",\"technicianId\":" + technician.getId() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.technicianId").value(technician.getId()));
    }

    @Test
    void returns400ForBlankRequiredField() throws Exception {
        mockMvc.perform(post("/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"deviceName\":\"   \",\"issueDescription\":\"Broken\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void returns404ForUnknownTicket() throws Exception {
        mockMvc.perform(get("/tickets/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TICKET_NOT_FOUND"));
    }

    @Test
    void returns409ForInvalidTransition() throws Exception {
        RepairTicket ticket = ticketService.create("Test tablet", "Battery problem", TicketPriority.NORMAL);

        mockMvc.perform(patch("/tickets/{id}/status", ticket.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"READY\",\"resolution\":\"Fixed\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_TRANSITION"));
    }

    @Test
    void returnsWorkloadReportWithAllStatuses() throws Exception {
        mockMvc.perform(get("/reports/workload"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.byStatus.RECEIVED").isNumber())
                .andExpect(jsonPath("$.byStatus.IN_PROGRESS").isNumber())
                .andExpect(jsonPath("$.byStatus.READY").isNumber())
                .andExpect(jsonPath("$.byStatus.ISSUED").isNumber())
                .andExpect(jsonPath("$.overdueCount").isNumber());
    }
}
