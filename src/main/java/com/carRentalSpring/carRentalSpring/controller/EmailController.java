package com.carRentalSpring.carRentalSpring.controller;

import com.carRentalSpring.carRentalSpring.dto.EmailRequest;
import com.carRentalSpring.carRentalSpring.services.email.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
@RequiredArgsConstructor
public class EmailController {
    private final EmailService emailService;

    @PostMapping("/send")
    public ResponseEntity<String> sendMail(
            @RequestParam String to,
            @RequestParam String subject,
            @RequestParam String content
    ) {
        emailService.sendEmail(to, subject, content);
        return ResponseEntity.ok("Gửi email thành công");
    }

    @PostMapping("/send_contact")
    @Async
    public ResponseEntity<String> sendMailContact(@RequestBody EmailRequest request) {
        emailService.sendEmail(request.getTo(), request.getSubject(), request.getContent());
        return ResponseEntity.ok("Yêu cầu gửi email đã được tiếp nhận");
    }

}
