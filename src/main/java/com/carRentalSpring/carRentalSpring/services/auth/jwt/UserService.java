package com.carRentalSpring.carRentalSpring.services.auth.jwt;

import com.carRentalSpring.carRentalSpring.dto.UserDto;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;
import java.util.Optional;

public interface UserService {
    UserDetailsService userDetailsService();

    List<UserDto> getAllUsers();

    void deleteUser(Long id);

    Optional<UserDto> getUserById(Long id);

    UserDto updateUser(Long id, UserDto userDto);
}
