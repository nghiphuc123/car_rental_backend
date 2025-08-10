package com.carRentalSpring.carRentalSpring.repository;

import com.carRentalSpring.carRentalSpring.entity.BookACar;
import com.carRentalSpring.carRentalSpring.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BrandRepository extends JpaRepository<Brand, Long> {
    boolean existsByName(String name);

    Optional<Brand> findByName(String name);
}
