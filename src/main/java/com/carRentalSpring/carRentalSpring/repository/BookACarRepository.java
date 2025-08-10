package com.carRentalSpring.carRentalSpring.repository;

import com.carRentalSpring.carRentalSpring.entity.BookACar;
import com.carRentalSpring.carRentalSpring.enums.BookCarStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookACarRepository extends JpaRepository<BookACar, Long> {
    List<BookACar> findAllByUserId(Long userId);

    List<BookACar> findByCarIdAndBookCarStatus(Long carId, BookCarStatus status);

    List<BookACar> findAllByCarIdAndBookCarStatus(Long carId, BookCarStatus bookCarStatus);

    List<BookACar> findAllByBookCarStatus(BookCarStatus status);

}
