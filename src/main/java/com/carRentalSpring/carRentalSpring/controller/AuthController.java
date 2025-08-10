package com.carRentalSpring.carRentalSpring.controller;


import com.carRentalSpring.carRentalSpring.enums.UserRole;
import com.carRentalSpring.carRentalSpring.utils.JWTUtil;
import com.carRentalSpring.carRentalSpring.entity.User;
import com.carRentalSpring.carRentalSpring.repository.UserRepository;
import com.carRentalSpring.carRentalSpring.services.auth.jwt.UserService;
import com.carRentalSpring.carRentalSpring.dto.AuthenticationRequest;
import com.carRentalSpring.carRentalSpring.dto.AuthenticationRespone;
import com.carRentalSpring.carRentalSpring.dto.SignupRequest;
import com.carRentalSpring.carRentalSpring.dto.UserDto;
import com.carRentalSpring.carRentalSpring.services.auth.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final AuthService authService;
    private final JWTUtil jwtUtil;
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;

    @PostMapping(value = "/signup", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> signupCustomer(
            @RequestPart("email") String email,
            @RequestPart("password") String password,
            @RequestPart("name") String name,
            @RequestPart("address") String address,
            @RequestPart("phone") String phone,
//            @RequestPart("isSelfDrive") Boolean isSelfDrive,
            @RequestPart(value = "gplxImage", required = false) MultipartFile gplxImage,
            @RequestPart(value = "cmndImage", required = false) MultipartFile cmndImage
    ) {
        SignupRequest signupRequest = new SignupRequest();
        signupRequest.setEmail(email);
        signupRequest.setPassword(password);
        signupRequest.setName(name);
        signupRequest.setAddress(address);
        signupRequest.setPhone(phone);
//        signupRequest.setIsSelfDrive(isSelfDrive);

        UserDto createdCustomerDto = authService.createCustomer(signupRequest, gplxImage, cmndImage);
        if (createdCustomerDto == null) {
            return new ResponseEntity<>("Customer not created", HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>(createdCustomerDto, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public AuthenticationRespone createAuthenticationToken(@RequestBody AuthenticationRequest authenticationRequest)
            throws BadCredentialsException, DisabledException, UsernameNotFoundException {

        try {
            // Xác thực người dùng với email và mật khẩu
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            authenticationRequest.getEmail(),
                            authenticationRequest.getPassword()
                    )
            );
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Incorrect username or password.");
        }

        // Lấy thông tin người dùng từ UserDetailsService
        final UserDetails userDetails = userService.userDetailsService().loadUserByUsername(authenticationRequest.getEmail());

        // Tìm người dùng trong repository theo email
        Optional<User> optionalUser = userRepository.findFirstByEmail(userDetails.getUsername());

        // Tạo JWT token cho người dùng
        final String jwt = jwtUtil.generateToken(userDetails);

        // Chuẩn bị phản hồi sau khi xác thực
        AuthenticationRespone authenticationResponse = new AuthenticationRespone();

        // Nếu tìm thấy người dùng trong database
        if (optionalUser.isPresent()) {
            authenticationResponse.setJwt(jwt);  // Thiết lập token JWT
            authenticationResponse.setUserId(optionalUser.get().getId());  // Thiết lập ID người dùng
            authenticationResponse.setUserRole(optionalUser.get().getUserRole());  // Thiết lập vai trò người dùng
        }
        return authenticationResponse;
    }

    @GetMapping("/google/success")
    public ResponseEntity<?> googleLoginSuccess(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof OAuth2User)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Không thể xác thực Google");
        }

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        // Tìm hoặc tạo mới người dùng
        Optional<User> optionalUser = userRepository.findFirstByEmail(email);

        User user;
        if (optionalUser.isPresent()) {
            user = optionalUser.get();
        } else {
            // Tạo user mới nếu chưa tồn tại
            user = new User();
            user.setEmail(email);
            user.setName(name);
            user.setPassword(""); // hoặc có thể set random chuỗi
            user.setUserRole(UserRole.CUSTOMER); // role mặc định
            userRepository.save(user);
        }

        // Tạo UserDetails từ entity
        UserDetails userDetails = userService.userDetailsService().loadUserByUsername(user.getEmail());

        // Sinh JWT
        String jwt = jwtUtil.generateToken(userDetails);

        // Chuẩn bị phản hồi
        AuthenticationRespone authenticationResponse = new AuthenticationRespone();
        authenticationResponse.setJwt(jwt);
        authenticationResponse.setUserId(user.getId());
        authenticationResponse.setUserRole(user.getUserRole());

        return ResponseEntity.ok(authenticationResponse);
    }

}
