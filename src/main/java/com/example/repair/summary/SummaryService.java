package com.example.repair.summary;

import com.example.repair.application.TicketNotFoundException;
import com.example.repair.application.TicketRepository;
import com.example.repair.config.SummaryProperties;
import com.example.repair.domain.RepairTicket;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class SummaryService {

    private final TicketRepository ticketRepository;
    private final SummaryProperties properties;
    private final StubClient stubClient;
    private final ExecutorService executorService;

    public SummaryService(TicketRepository ticketRepository, SummaryProperties properties,
                          StubClient stubClient, ExecutorService executorService) {
        this.ticketRepository = ticketRepository;
        this.properties = properties;
        this.stubClient = stubClient;
        this.executorService = executorService;
    }

    public SummaryResponse getSummary(Long ticketId) {
        RepairTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        CompletableFuture<PartsInfo> partsFuture = CompletableFuture.supplyAsync(
                () -> stubClient.fetchParts(properties.getPartsUrl(), ticket.getDeviceName()), executorService);
        CompletableFuture<DeliveryInfo> deliveryFuture = CompletableFuture.supplyAsync(
                () -> stubClient.fetchDelivery(properties.getDeliveryUrl(), ticket.getDeviceName()), executorService);

        long timeoutNanos = timeout().toNanos();
        long deadline = System.nanoTime() + timeoutNanos;

        SummaryResponse response = new SummaryResponse();
        response.setTicketId(ticket.getId());
        response.setStatus(ticket.getStatus());

        try {
            response.setParts(partsFuture.get(remainingNanos(deadline), TimeUnit.NANOSECONDS));
        } catch (TimeoutException exception) {
            partsFuture.cancel(true);
            response.setPartsError("Parts service timed out");
        } catch (ExecutionException exception) {
            response.setPartsError("Parts service failed: " + rootMessage(exception));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            response.setPartsError("Parts service was interrupted");
        }

        try {
            response.setDelivery(deliveryFuture.get(remainingNanos(deadline), TimeUnit.NANOSECONDS));
        } catch (TimeoutException exception) {
            deliveryFuture.cancel(true);
            response.setDeliveryError("Delivery service timed out");
        } catch (ExecutionException exception) {
            response.setDeliveryError("Delivery service failed: " + rootMessage(exception));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            response.setDeliveryError("Delivery service was interrupted");
        }

        return response;
    }

    private Duration timeout() {
        Duration timeout = properties.getTimeout();
        if (timeout == null || timeout.isNegative() || timeout.isZero()) {
            return Duration.ofSeconds(2);
        }
        return timeout;
    }

    private long remainingNanos(long deadline) {
        long remaining = deadline - System.nanoTime();
        return Math.max(remaining, 0L);
    }

    private String rootMessage(ExecutionException exception) {
        Throwable cause = exception.getCause();
        if (cause == null) {
            return exception.getMessage();
        }
        return cause.getMessage();
    }
}
