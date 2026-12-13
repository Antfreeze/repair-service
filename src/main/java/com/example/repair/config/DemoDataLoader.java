package com.example.repair.config;

import com.example.repair.application.TechnicianRepository;
import com.example.repair.application.TicketService;
import com.example.repair.domain.RepairTicket;
import com.example.repair.domain.Technician;
import com.example.repair.domain.TicketPriority;
import com.example.repair.domain.TicketStatus;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DemoDataLoader implements CommandLineRunner {

    private final TechnicianRepository technicianRepository;
    private final TicketService ticketService;

    public DemoDataLoader(TechnicianRepository technicianRepository, TicketService ticketService) {
        this.technicianRepository = technicianRepository;
        this.ticketService = ticketService;
    }

    @Override
    public void run(String... args) {
        Technician first = technicianRepository.save(new Technician(null, "Ivan Petrov"));
        Technician second = technicianRepository.save(new Technician(null, "Anna Smirnova"));

        ticketService.create("Lenovo ThinkPad", "Laptop does not turn on", TicketPriority.NORMAL);

        RepairTicket urgent = ticketService.create("Samsung Galaxy", "Broken screen", TicketPriority.URGENT);
        ticketService.changeStatus(urgent.getId(), TicketStatus.IN_PROGRESS, first.getId(), null);

        RepairTicket ready = ticketService.create("Huawei MatePad", "Battery drains too fast", TicketPriority.NORMAL);
        ticketService.changeStatus(ready.getId(), TicketStatus.IN_PROGRESS, second.getId(), null);
        ticketService.changeStatus(ready.getId(), TicketStatus.READY, null, "Battery replaced");

        RepairTicket issued = ticketService.create("Apple iPhone", "Charging port does not work", TicketPriority.URGENT);
        ticketService.changeStatus(issued.getId(), TicketStatus.IN_PROGRESS, first.getId(), null);
        ticketService.changeStatus(issued.getId(), TicketStatus.READY, null, "Charging port replaced");
        ticketService.changeStatus(issued.getId(), TicketStatus.ISSUED, null, null);
    }
}
