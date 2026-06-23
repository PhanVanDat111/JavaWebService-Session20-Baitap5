package com.example.bt5.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;

public record CheckoutRequest(@NotEmpty List<CheckoutItemRequest> items) {}
