package com.carRentalSpring.carRentalSpring.controller;

import com.carRentalSpring.carRentalSpring.entity.Rating;
import com.carRentalSpring.carRentalSpring.services.customer.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {
    @Autowired
    private RatingService ratingService;

    @PostMapping("/car/{carId}/user/{userId}")
    public ResponseEntity<Rating> rateCar(
            @PathVariable Long carId,
            @PathVariable Long userId,
            @RequestParam double score,
            @RequestParam String content) {
        return ResponseEntity.ok(ratingService.rateCar(carId, userId, score, content));
    }

    @GetMapping("/car/{carId}")
    public ResponseEntity<List<Rating>> getRatingsByCarId(@PathVariable Long carId) {
        List<Rating> ratings = ratingService.getRatingsByCarId(carId);
        return ResponseEntity.ok(ratings);
    }
}
