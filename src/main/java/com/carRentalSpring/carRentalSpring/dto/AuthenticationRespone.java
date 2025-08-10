package com.carRentalSpring.carRentalSpring.dto;


import com.carRentalSpring.carRentalSpring.enums.UserRole;
import lombok.Data;

@Data
public class AuthenticationRespone {

    private String jwt;

    private UserRole userRole;

    private Long userId;

}
