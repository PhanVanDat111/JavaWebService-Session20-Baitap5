package com.example.bt5.controller;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bt5.dto.BookingResult;
import com.example.bt5.dto.CheckoutRequest;
import com.example.bt5.service.BookingService;

@RestController
@RequestMapping("/api/concert/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @PostMapping("/checkout")
    public BookingResult checkout(@Valid @RequestBody CheckoutRequest request) {
        return bookingService.checkout(request);
    }
}
