package com.carRentalSpring.carRentalSpring.dto;

import com.carRentalSpring.carRentalSpring.enums.UserRole;
import lombok.Data;

@Data
public class UserDto {
    private Long id;

    private String name;

    private String email;

    private String address;

    private String phone;

    private UserRole userRole;

    private String driverLicenseImage;

    private String identityCardImage;

//    private Boolean isSelfDrive;
}
