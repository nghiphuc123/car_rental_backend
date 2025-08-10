package com.carRentalSpring.carRentalSpring.services.customer;

import com.carRentalSpring.carRentalSpring.entity.Comment;
import org.springframework.stereotype.Service;

public interface CommentService {
    public Comment addComment(Long userId, Long carId, String content);
}
