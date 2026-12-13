package com.example.repair.web;

import com.example.repair.domain.RepairTicket;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TicketDtoMapper {

    public TicketDto toDto(RepairTicket ticket) {
        TicketDto dto = new TicketDto();
        dto.setId(ticket.getId());
        dto.setDeviceName(ticket.getDeviceName());
        dto.setIssueDescription(ticket.getIssueDescription());
        dto.setPriority(ticket.getPriority());
        dto.setStatus(ticket.getStatus());
        dto.setReceivedAt(ticket.getReceivedAt());
        dto.setDueAt(ticket.getDueAt());
        dto.setTechnicianId(ticket.getTechnicianId());
        dto.setResolution(ticket.getResolution());
        return dto;
    }

    public List<TicketDto> toDtoList(List<RepairTicket> tickets) {
        List<TicketDto> result = new ArrayList<>();
        for (RepairTicket ticket : tickets) {
            result.add(toDto(ticket));
        }
        return result;
    }
}
