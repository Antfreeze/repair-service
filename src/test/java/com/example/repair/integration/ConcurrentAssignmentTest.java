package com.example.repair.integration;

import com.example.repair.application.TechnicianRepository;
import com.example.repair.application.TicketService;
import com.example.repair.domain.RepairTicket;
import com.example.repair.domain.Technician;
import com.example.repair.domain.TicketPriority;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

@SpringBootTest
class ConcurrentAssignmentTest {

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
    void onlyOneOfTwoConcurrentAssignmentsWins() throws Exception {
        List<Technician> technicians = technicianRepository.findAll();
        assertTrue(technicians.size() >= 2);

        RepairTicket ticket = ticketService.create("Concurrent device", "Problem", TicketPriority.NORMAL);
        CyclicBarrier barrier = new CyclicBarrier(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<AssignmentResult> first = executor.submit(
                    assign(ticket.getId(), technicians.get(0).getId(), barrier));
            Future<AssignmentResult> second = executor.submit(
                    assign(ticket.getId(), technicians.get(1).getId(), barrier));

            AssignmentResult firstResult = first.get(10, TimeUnit.SECONDS);
            AssignmentResult secondResult = second.get(10, TimeUnit.SECONDS);

            int successCount = 0;
            int conflictCount = 0;
            AssignmentResult successful = null;

            if (firstResult.status == 200) {
                successCount = successCount + 1;
                successful = firstResult;
            }
            if (secondResult.status == 200) {
                successCount = successCount + 1;
                successful = secondResult;
            }
            if (firstResult.status == 409) {
                conflictCount = conflictCount + 1;
            }
            if (secondResult.status == 409) {
                conflictCount = conflictCount + 1;
            }

            assertEquals(1, successCount);
            assertEquals(1, conflictCount);
            assertEquals(successful.technicianId, ticketService.getById(ticket.getId()).getTechnicianId());
        } finally {
            executor.shutdownNow();
        }
    }

    private Callable<AssignmentResult> assign(Long ticketId, Long technicianId, CyclicBarrier barrier) {
        return () -> {
            barrier.await(5, TimeUnit.SECONDS);
            MvcResult result = mockMvc.perform(patch("/tickets/{id}/status", ticketId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"status\":\"IN_PROGRESS\",\"technicianId\":" + technicianId + "}"))
                    .andReturn();
            return new AssignmentResult(result.getResponse().getStatus(), technicianId);
        };
    }

    private static class AssignmentResult {

        private final int status;
        private final Long technicianId;

        private AssignmentResult(int status, Long technicianId) {
            this.status = status;
            this.technicianId = technicianId;
        }
    }
}
