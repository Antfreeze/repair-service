package com.example.repair.summary;

import com.example.repair.application.TicketService;
import com.example.repair.domain.RepairTicket;
import com.example.repair.domain.TicketPriority;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class SummaryIntegrationTest {

    private static final HttpServer PARTS_SERVER = startServer(
            "/parts", 0, "{\"available\":true,\"details\":\"Parts in stock\"}");
    private static final HttpServer DELIVERY_SERVER = startServer(
            "/delivery", 2000, "{\"days\":3,\"details\":\"Standard delivery\"}");

    @Autowired
    private WebApplicationContext applicationContext;

    @Autowired
    private TicketService ticketService;

    private MockMvc mockMvc;

    @DynamicPropertySource
    static void summaryProperties(DynamicPropertyRegistry registry) {
        registry.add("summary.parts-url", () -> "http://127.0.0.1:" + PARTS_SERVER.getAddress().getPort() + "/parts");
        registry.add("summary.delivery-url", () -> "http://127.0.0.1:" + DELIVERY_SERVER.getAddress().getPort() + "/delivery");
        registry.add("summary.timeout", () -> "500ms");
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(applicationContext).build();
    }

    @AfterAll
    static void stopServers() {
        PARTS_SERVER.stop(0);
        DELIVERY_SERVER.stop(0);
    }

    @Test
    void keepsSuccessfulPartAndReportsDeliveryTimeout() throws Exception {
        RepairTicket ticket = ticketService.create("Summary phone", "Broken screen", TicketPriority.NORMAL);

        mockMvc.perform(get("/tickets/{id}/summary", ticket.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticketId").value(ticket.getId()))
                .andExpect(jsonPath("$.status").value("RECEIVED"))
                .andExpect(jsonPath("$.parts.available").value(true))
                .andExpect(jsonPath("$.parts.details").value("Parts in stock"))
                .andExpect(jsonPath("$.deliveryError").value(containsString("timed out")));
    }

    private static HttpServer startServer(String path, long delayMillis, String responseBody) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext(path, exchange -> {
                if (delayMillis > 0) {
                    try {
                        Thread.sleep(delayMillis);
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                    }
                }
                byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream output = exchange.getResponseBody()) {
                    output.write(bytes);
                }
            });
            server.start();
            return server;
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
