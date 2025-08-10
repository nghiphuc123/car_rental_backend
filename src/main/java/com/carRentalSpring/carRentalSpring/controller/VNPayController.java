package com.carRentalSpring.carRentalSpring.controller;

import com.carRentalSpring.carRentalSpring.services.vnpay.VNPayService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/vnpay")
@RequiredArgsConstructor
public class VNPayController {

    private final VNPayService vnPayService;

    @GetMapping("/create")
    public ResponseEntity<String> createPayment(
            @RequestParam("amount") int amount,
            HttpServletRequest request
    ) {
        String vnpUrl = vnPayService.createVNPayPayment(amount, request);
        return ResponseEntity.ok(vnpUrl);
    }
}
