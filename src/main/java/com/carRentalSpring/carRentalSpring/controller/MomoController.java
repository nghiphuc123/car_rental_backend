package com.carRentalSpring.carRentalSpring.controller;

import com.carRentalSpring.carRentalSpring.dto.PaymentRequestDto;
import com.carRentalSpring.carRentalSpring.services.momo.MomoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/momo")
@RequiredArgsConstructor
public class MomoController {

    private final MomoService momoService;

    @PostMapping("/create-payment")
    public ResponseEntity<?> createPayment(@RequestBody PaymentRequestDto dto) {
        return momoService.createPayment(dto);
    }

    @PostMapping("/notify")
    public ResponseEntity<String> handleIPN(@RequestBody String requestBody) {
        return momoService.handleIPN(requestBody);
    }
}
