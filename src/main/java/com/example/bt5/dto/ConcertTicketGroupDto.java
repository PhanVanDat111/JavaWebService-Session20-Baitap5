package com.example.bt5.dto;

import java.util.List;

public record ConcertTicketGroupDto(String concertName, List<TicketCategoryDto> tickets) {}
