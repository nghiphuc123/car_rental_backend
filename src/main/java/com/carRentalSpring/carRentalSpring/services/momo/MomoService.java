package com.carRentalSpring.carRentalSpring.services.momo;

import com.carRentalSpring.carRentalSpring.dto.PaymentRequestDto;
import org.springframework.http.ResponseEntity;

public interface MomoService {

    ResponseEntity<?> createPayment(PaymentRequestDto dto);
    ResponseEntity<String> handleIPN(String requestBody);
}
