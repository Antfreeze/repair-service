package com.example.repair.web;

import com.example.repair.application.TicketService;
import com.example.repair.domain.RepairTicket;
import com.example.repair.domain.TicketPriority;
import com.example.repair.domain.TicketStatus;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final TicketDtoMapper mapper;

    public TicketController(TicketService ticketService, TicketDtoMapper mapper) {
        this.ticketService = ticketService;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<TicketDto> create(@Valid @RequestBody CreateTicketRequest request) {
        RepairTicket ticket = ticketService.create(request.getDeviceName(), request.getIssueDescription(), request.getPriority());
        TicketDto dto = mapper.toDto(ticket);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(dto.getId())
                .toUri();
        return ResponseEntity.created(location).body(dto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketDto> getById(@PathVariable Long id) {
        RepairTicket ticket = ticketService.getById(id);
        return ResponseEntity.ok(mapper.toDto(ticket));
    }

    @GetMapping
    public List<TicketDto> findAll(@RequestParam(required = false) TicketStatus status,
                                   @RequestParam(required = false) TicketPriority priority) {
        return mapper.toDtoList(ticketService.findAll(status, priority));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TicketDto> changeStatus(@PathVariable Long id,
                                                 @RequestBody ChangeStatusRequest request) {
        RepairTicket ticket = ticketService.changeStatus(id, request.getStatus(), request.getTechnicianId(), request.getResolution());
        return ResponseEntity.ok(mapper.toDto(ticket));
    }
}
