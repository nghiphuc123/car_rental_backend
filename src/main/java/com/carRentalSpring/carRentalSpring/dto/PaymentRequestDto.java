package com.carRentalSpring.carRentalSpring.dto;

import lombok.Data;

@Data
public class PaymentRequestDto {
//    private Long bookingId;
    private String orderId;
    private Long amount;
    private String orderInfo;
    private String redirectUrl;
    private String ipnUrl;
    private String paymentType;
}
