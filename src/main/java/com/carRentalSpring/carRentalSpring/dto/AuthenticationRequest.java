package com.carRentalSpring.carRentalSpring.dto;

import lombok.Data;

@Data
public class AuthenticationRequest {
    private String email;

    private String password;

    private String address;

    private String phone;
}
