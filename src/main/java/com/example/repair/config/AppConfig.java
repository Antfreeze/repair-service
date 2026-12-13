package com.example.repair.config;

import com.example.repair.application.ReportService;
import com.example.repair.application.TechnicianRepository;
import com.example.repair.application.TicketRepository;
import com.example.repair.application.TicketService;
import com.example.repair.summary.StubClient;
import com.example.repair.summary.SummaryService;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;

import java.time.Clock;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
@EnableConfigurationProperties({SlaProperties.class, SummaryProperties.class})
public class AppConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public TicketService ticketService(TicketRepository ticketRepository,
                                       TechnicianRepository technicianRepository,
                                       Clock clock,
                                       SlaProperties slaProperties) {
        return new TicketService(ticketRepository, technicianRepository, clock,
                slaProperties.getNormal(), slaProperties.getUrgent());
    }

    @Bean
    public ReportService reportService(TicketRepository ticketRepository, Clock clock) {
        return new ReportService(ticketRepository, clock);
    }

    @Bean
    public StubClient stubClient(ObjectMapper objectMapper) {
        return new StubClient(objectMapper);
    }

    @Bean(destroyMethod = "shutdown")
    public ExecutorService summaryExecutor() {
        return Executors.newFixedThreadPool(4);
    }

    @Bean
    public SummaryService summaryService(TicketRepository ticketRepository,
                                         SummaryProperties summaryProperties,
                                         StubClient stubClient,
                                         ExecutorService summaryExecutor) {
        return new SummaryService(ticketRepository, summaryProperties, stubClient, summaryExecutor);
    }
}
