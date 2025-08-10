package com.carRentalSpring.carRentalSpring.services.admin;

import com.carRentalSpring.carRentalSpring.entity.Brand;
import com.carRentalSpring.carRentalSpring.entity.Contact;

import java.util.List;

public interface ContactService {
    List<Contact> getAllContacts();

    void deleteContact(Long id);
}
