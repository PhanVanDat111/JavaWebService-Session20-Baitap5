package com.example.bt5.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bt5.dto.ConcertTicketGroupDto;
import com.example.bt5.service.TicketQueryService;

@RestController
@RequestMapping("/api/concert/tickets")
@RequiredArgsConstructor
public class TicketController {
    private final TicketQueryService ticketQueryService;

    @GetMapping("/available")
    public List<ConcertTicketGroupDto> availableTickets() {
        return ticketQueryService.availableTickets();
    }
}
