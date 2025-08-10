package com.carRentalSpring.carRentalSpring.controller;

import com.carRentalSpring.carRentalSpring.entity.Comment;
import com.carRentalSpring.carRentalSpring.repository.CommentRepository;
import com.carRentalSpring.carRentalSpring.services.customer.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private CommentRepository commentRepository;

    @PostMapping("/car/{carId}/user/{userId}")
    public Comment addComment(@PathVariable Long carId,
                              @PathVariable Long userId,
                              @RequestBody String content) {
        return commentService.addComment(userId, carId, content);
    }

    @GetMapping("/car/{carId}")
    public List<Comment> getCommentsByCar(@PathVariable Long carId) {
        return commentRepository.findByCarId(carId);
    }

}
