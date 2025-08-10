package com.carRentalSpring.carRentalSpring.services.auth.jwt;

import com.carRentalSpring.carRentalSpring.dto.UserDto;
import com.carRentalSpring.carRentalSpring.entity.User;
import com.carRentalSpring.carRentalSpring.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserDetailsService userDetailsService(){
        return new UserDetailsService() {
            @Override
            public UserDetails loadUserByUsername(String username)  {
                return userRepository.findFirstByEmail(username)
                        .orElseThrow(() -> new UsernameNotFoundException("User not found!"));
            }
        };
    }

    @Override
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream().map(User::getUserDto).collect(Collectors.toList());
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public Optional<UserDto> getUserById(Long id) {
        return userRepository.findById(id).map(User::getUserDto);
    }


    @Override
    public UserDto updateUser(Long id, UserDto userDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không thể tìm thấy nguười dùng với ID: " + id));

        // Check email đã tồn tại ở user khác chưa
        if (userDto.getEmail() != null && !userDto.getEmail().equals(user.getEmail())) {
            boolean emailExists = userRepository.findFirstByEmail(userDto.getEmail())
                    .filter(u -> !u.getId().equals(id))
                    .isPresent();
            if (emailExists) {
                throw new RuntimeException("Email đã tồn tại: " + userDto.getEmail());
            }
            user.setEmail(userDto.getEmail());
        }

        if (userDto.getName() != null) user.setName(userDto.getName());
        if (userDto.getAddress() != null) user.setAddress(userDto.getAddress());
        if (userDto.getPhone() != null) user.setPhone(userDto.getPhone());
        if (userDto.getUserRole() != null) user.setUserRole(userDto.getUserRole());
        // Cập nhật CMND
        if (userDto.getIdentityCardImage() != null) {
            if (userDto.getIdentityCardImage().isEmpty()) {
                user.setIdentityCardImage(null); // Xoá ảnh
            } else {
                user.setIdentityCardImage(userDto.getIdentityCardImage()); // Cập nhật ảnh mới
            }
        }

// Cập nhật GPLX
        if (userDto.getDriverLicenseImage() != null) {
            if (userDto.getDriverLicenseImage().isEmpty()) {
                user.setDriverLicenseImage(null);
            } else {
                user.setDriverLicenseImage(userDto.getDriverLicenseImage());
            }
        }



        return userRepository.save(user).getUserDto();
    }



}
