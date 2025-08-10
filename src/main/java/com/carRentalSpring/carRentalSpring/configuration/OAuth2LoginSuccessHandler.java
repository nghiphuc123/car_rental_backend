package com.carRentalSpring.carRentalSpring.configuration;

import com.carRentalSpring.carRentalSpring.repository.UserRepository;
import com.carRentalSpring.carRentalSpring.services.auth.jwt.UserService;
import com.carRentalSpring.carRentalSpring.utils.JWTUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import com.carRentalSpring.carRentalSpring.entity.User;
import com.carRentalSpring.carRentalSpring.enums.UserRole;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final UserService userService;
    private final JWTUtil jwtUtil;


    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        Optional<User> optionalUser = userRepository.findFirstByEmail(email);

        User user;
        if (optionalUser.isPresent()) {
            user = optionalUser.get();
        } else {
            user = new User();
            user.setEmail(email);
            user.setName(name);
            user.setPassword("");
            user.setUserRole(UserRole.CUSTOMER);
            userRepository.save(user);
        }

        UserDetails userDetails = userService.userDetailsService().loadUserByUsername(user.getEmail());
        String jwt = jwtUtil.generateToken(userDetails);

        // Trả về JWT trong response (ví dụ JSON) hoặc redirect về frontend với token
//        response.setContentType("application/json");
        String redirectUrl = "http://localhost:4200/login"
                + "?jwt=" + jwt
                + "&userId=" + user.getId()
                + "&role=" + user.getUserRole().name();

        response.sendRedirect(redirectUrl);
    }

}
