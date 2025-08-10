package com.carRentalSpring.carRentalSpring.repository;

import com.carRentalSpring.carRentalSpring.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    List<Rating> findByCarId(Long carId);

    Optional<Rating> findByCarIdAndUserId(Long carId, Long userId);

}
