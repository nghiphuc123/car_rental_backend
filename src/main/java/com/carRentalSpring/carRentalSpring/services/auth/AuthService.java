package com.carRentalSpring.carRentalSpring.services.auth;

import com.carRentalSpring.carRentalSpring.dto.SignupRequest;
import com.carRentalSpring.carRentalSpring.dto.UserDto;
import com.carRentalSpring.carRentalSpring.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

public interface AuthService {
    UserDto createCustomer(SignupRequest signupRequest, MultipartFile gplxImage, MultipartFile cmndImage);

    boolean hasCustomerWithEmail(String email);
}
