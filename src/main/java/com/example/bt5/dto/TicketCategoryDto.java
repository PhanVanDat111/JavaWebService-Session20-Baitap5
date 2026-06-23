package com.example.bt5.dto;

import java.math.BigDecimal;

public record TicketCategoryDto(Long id, String name, BigDecimal price, int remainingQuantity) {}
