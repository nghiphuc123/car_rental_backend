package com.carRentalSpring.carRentalSpring.services.customer;

import com.carRentalSpring.carRentalSpring.entity.Car;
import com.carRentalSpring.carRentalSpring.entity.Comment;
import com.carRentalSpring.carRentalSpring.entity.User;
import com.carRentalSpring.carRentalSpring.repository.CarRepository;
import com.carRentalSpring.carRentalSpring.repository.CommentRepository;
import com.carRentalSpring.carRentalSpring.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService{

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CarRepository carRepository;

    @Override
    public Comment addComment(Long userId, Long carId, String content) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new RuntimeException("Car not found"));

        // Kiểm tra trùng nội dung comment
        if (commentRepository.existsByUserAndCarAndContent(user, car, content)) {
            throw new RuntimeException("Bình luận đã tồn tại.");
        }

        Comment comment = new Comment();
        comment.setUser(user);
        comment.setCar(car);
        comment.setContent(content);

        return commentRepository.save(comment);
    }

}
