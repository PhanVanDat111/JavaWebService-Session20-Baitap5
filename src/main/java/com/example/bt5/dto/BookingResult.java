package com.example.bt5.dto;

import java.math.BigDecimal;

public record BookingResult(Long orderId, BigDecimal totalAmount, String qrCodeUrl, String status) {}
