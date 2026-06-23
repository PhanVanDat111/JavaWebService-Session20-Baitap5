package com.example.bt5.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bt5.dto.QrCodeRequest;
import com.example.bt5.dto.QrCodeResponse;

@RestController
@RequestMapping("/mock/qr")
public class MockQrController {
    @PostMapping
    public QrCodeResponse generate(@RequestBody QrCodeRequest request) {
        return new QrCodeResponse("http://localhost:8085/mock/qr/" + request.orderId() + ".png");
    }
}
