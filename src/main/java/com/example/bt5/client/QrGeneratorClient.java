package com.example.bt5.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.bt5.dto.QrCodeRequest;
import com.example.bt5.dto.QrCodeResponse;

@FeignClient(name = "qrGeneratorClient", url = "${qr.client.url}")
public interface QrGeneratorClient {
    @PostMapping("/mock/qr")
    public QrCodeResponse generate(@RequestBody QrCodeRequest request);
}
