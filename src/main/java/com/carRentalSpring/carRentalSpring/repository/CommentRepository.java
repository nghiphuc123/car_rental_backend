package com.carRentalSpring.carRentalSpring.repository;

import com.carRentalSpring.carRentalSpring.entity.Car;
import com.carRentalSpring.carRentalSpring.entity.Comment;
import com.carRentalSpring.carRentalSpring.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByCarId(Long carId);
    // CommentRepository.java
    boolean existsByUserAndCarAndContent(User user, Car car, String content);

}
