package com.carRentalSpring.carRentalSpring.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class SignupRequest {

    private String email;
    private String name;
    private String password;
    private String address;
    private String phone;

    // Thêm file ảnh
    private MultipartFile driverLicenseImage;
    private MultipartFile identityCardImage;
//    private Boolean isSelfDrive;
}
