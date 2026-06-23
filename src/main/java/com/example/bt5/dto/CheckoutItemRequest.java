package com.example.bt5.dto;

import jakarta.validation.constraints.NotNull;

public record CheckoutItemRequest(@NotNull Long ticketCategoryId, @NotNull Integer quantity) {}
