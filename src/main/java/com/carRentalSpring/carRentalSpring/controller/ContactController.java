package com.carRentalSpring.carRentalSpring.controller;

import com.carRentalSpring.carRentalSpring.entity.Brand;
import com.carRentalSpring.carRentalSpring.entity.Contact;
import com.carRentalSpring.carRentalSpring.services.admin.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @GetMapping("/getAllContact")
    public ResponseEntity<List<Contact>> getAllBrands() {
        List<Contact> contacts = contactService.getAllContacts();
        return ResponseEntity.ok(contacts);
    }

    @DeleteMapping("/contact/{id}")
    public ResponseEntity<String> deleteBrand(@PathVariable Long id) {
        try {
            contactService.deleteContact(id);
            return ResponseEntity.ok("Xóa liên hệ thành công");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
