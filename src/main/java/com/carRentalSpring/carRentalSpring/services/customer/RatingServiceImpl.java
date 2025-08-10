package com.carRentalSpring.carRentalSpring.services.customer;

import com.carRentalSpring.carRentalSpring.entity.Car;
import com.carRentalSpring.carRentalSpring.entity.Rating;
import com.carRentalSpring.carRentalSpring.entity.User;
import com.carRentalSpring.carRentalSpring.repository.CarRepository;
import com.carRentalSpring.carRentalSpring.repository.RatingRepository;
import com.carRentalSpring.carRentalSpring.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RatingServiceImpl implements RatingService {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private UserRepository userRepository;
    @Override
    public Rating rateCar(Long carId, Long userId, double score, String content) {
        Car car = carRepository.findById(carId).orElseThrow(() -> new RuntimeException("Xe không tồn tại"));
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        Optional<Rating> existing = ratingRepository.findByCarIdAndUserId(carId, userId);
        Rating rating = existing.orElse(new Rating());
        rating.setCar(car);
        rating.setUser(user);
        rating.setScore(score);
        rating.setContent(content);
        return ratingRepository.save(rating);
    }

    @Override
    public List<Rating> getRatingsByCarId(Long carId) {
        return ratingRepository.findByCarId(carId);
    }
}
