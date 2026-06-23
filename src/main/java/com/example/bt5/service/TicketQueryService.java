package com.example.bt5.service;

import java.util.List;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import com.example.bt5.dto.ConcertTicketGroupDto;
import com.example.bt5.dto.TicketCategoryDto;
import com.example.bt5.repository.TicketCategoryRepository;

@Service
@RequiredArgsConstructor
public class TicketQueryService {
    private final TicketCategoryRepository ticketCategoryRepository;

    public List<ConcertTicketGroupDto> availableTickets() {
        return ticketCategoryRepository.findAll().stream()
                .filter(ticket -> ticket.getRemainingQuantity() > 0)
                .collect(Collectors.groupingBy(ticket -> ticket.getConcert().getName()))
                .entrySet().stream()
                .map(entry -> new ConcertTicketGroupDto(
                        entry.getKey(),
                        entry.getValue().stream()
                                .map(ticket -> new TicketCategoryDto(ticket.getId(), ticket.getName(), ticket.getPrice(), ticket.getRemainingQuantity()))
                                .toList()))
                .toList();
    }
}
