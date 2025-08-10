package com.carRentalSpring.carRentalSpring.services.auth;

import com.carRentalSpring.carRentalSpring.dto.SignupRequest;
import com.carRentalSpring.carRentalSpring.dto.UserDto;
import com.carRentalSpring.carRentalSpring.entity.User;
import com.carRentalSpring.carRentalSpring.enums.UserRole;
import com.carRentalSpring.carRentalSpring.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    @PostConstruct
    public void createAdminAccount() {
        User adminAccount = userRepository.findByUserRole(UserRole.ADMIN);
        if(adminAccount == null){
            User newAdminAccount = new User();
            newAdminAccount.setName("Admin");
            newAdminAccount.setEmail("admin@test.com");
            newAdminAccount.setAddress("TPHCM");
            newAdminAccount.setPhone("0968206558");
            newAdminAccount.setPassword(new BCryptPasswordEncoder().encode("admin"));
            newAdminAccount.setUserRole(UserRole.ADMIN);
            userRepository.save(newAdminAccount);
            System.out.println("Admin account created successfully");
        }
    }

    @Override
    public UserDto createCustomer(SignupRequest signupRequest, MultipartFile gplxImage, MultipartFile cmndImage) {
        // Kiểm tra các trường bắt buộc
        if (signupRequest.getName() == null || signupRequest.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên không được để trống");
        }

        if (signupRequest.getEmail() == null || signupRequest.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email không được để trống");
        }

        if (!signupRequest.getEmail().matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            throw new IllegalArgumentException("Email không hợp lệ");
        }

        if (signupRequest.getPhone() == null || !signupRequest.getPhone().matches("^(0|\\+84)[0-9]{9}$")) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ");
        }

        if (signupRequest.getPassword() == null || signupRequest.getPassword().length() < 6) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự");
        }

        if (signupRequest.getAddress() == null || signupRequest.getAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("Địa chỉ không được để trống");
        }

        // Kiểm tra email đã tồn tại
        if (hasCustomerWithEmail(signupRequest.getEmail())) {
            throw new IllegalArgumentException("Email đã được sử dụng");
        }

        // Nếu mọi thứ đều hợp lệ, tiến hành tạo người dùng
        User user = new User();
        user.setName(signupRequest.getName());
        user.setEmail(signupRequest.getEmail());
        user.setAddress(signupRequest.getAddress());
        user.setPhone(signupRequest.getPhone());
        user.setPassword(new BCryptPasswordEncoder().encode(signupRequest.getPassword()));
        user.setUserRole(UserRole.CUSTOMER);

        try {
            if (gplxImage != null && !gplxImage.isEmpty()) {
                String mimeType = gplxImage.getContentType();
                String base64 = Base64.getEncoder().encodeToString(gplxImage.getBytes());
                user.setDriverLicenseImage("data:" + mimeType + ";base64," + base64);
            }

            if (cmndImage != null && !cmndImage.isEmpty()) {
                String mimeType = cmndImage.getContentType();
                String base64 = Base64.getEncoder().encodeToString(cmndImage.getBytes());
                user.setIdentityCardImage("data:" + mimeType + ";base64," + base64);
            }
        } catch (Exception e) {
            throw new RuntimeException("Lỗi xử lý ảnh: " + e.getMessage());
        }

        User createUser = userRepository.save(user);
        UserDto userDto = new UserDto();
        userDto.setId(createUser.getId());
        return userDto;
    }


    @Override
    public boolean hasCustomerWithEmail(String email) {
        return userRepository.findFirstByEmail(email).isPresent();
    }
}

