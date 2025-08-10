package com.carRentalSpring.carRentalSpring.services.customer;

import com.carRentalSpring.carRentalSpring.entity.Comment;
import com.carRentalSpring.carRentalSpring.entity.Rating;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


public interface RatingService {

    public Rating rateCar(Long carId, Long userId, double score, String content);

    public List<Rating> getRatingsByCarId(Long carId);
}
