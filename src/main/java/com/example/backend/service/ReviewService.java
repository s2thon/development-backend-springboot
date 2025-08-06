package com.example.backend.service;

import java.util.List;

import com.example.backend.dto.ReviewDto;
import com.example.backend.entity.Review;

public interface ReviewService {
    Review save(Long productId, Long userId, int rating, String comment);
    List<ReviewDto> findByProductId(Long productId);
}
