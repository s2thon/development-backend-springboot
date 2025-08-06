package com.example.backend.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.backend.dto.ReviewDto;
import com.example.backend.entity.Product;
import com.example.backend.entity.Review;
import com.example.backend.entity.User;
import com.example.backend.repository.ProductRepository;
import com.example.backend.repository.ReviewRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.ReviewService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;

    @Override
    @Transactional
    public Review save(Long productId, Long userId, int rating, String comment) {
        Product product = productRepo.findById(productId)
            .orElseThrow(() -> new IllegalArgumentException("Invalid product id: " + productId));
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("Invalid user id: " + userId));

        Review review = Review.builder()
            .rating(rating)
            .comment(comment)
            .createdAt(LocalDateTime.now())
            .product(product)
            .user(user)
            .build();

        Review savedReview = reviewRepo.save(review);

        // Ürünün ortalama puan ve yorum sayısını GÜNCELLE
        updateProductRating(product);

        return savedReview;
    }

    // Ürün puanını güncelleme mantığını ayrı bir metoda taşıdık
    private void updateProductRating(Product product) {
        List<Review> reviews = reviewRepo.findByProductId(product.getId());
        double avgRating = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        
        // BigDecimal ile daha hassas hesaplama
        product.setRate(BigDecimal.valueOf(avgRating).setScale(2, RoundingMode.HALF_UP));
        product.setReviewCount(reviews.size());
        productRepo.save(product);
    }


    @Override
    public List<ReviewDto> findByProductId(Long productId) {
        return reviewRepo.findByProductId(productId).stream()
            .map(this::toDtoWithUserName) // toDto metodunu çağırıyoruz
            .collect(Collectors.toList());
    }

    // Entity'den DTO'ya dönüşüm için yardımcı metod
    private ReviewDto toDtoWithUserName(Review r) {
        String userName = (r.getUser() != null) ? r.getUser().getFirstName() : "Anonymous"; // veya getUsername()
        return new ReviewDto(
            r.getId(),
            r.getRating(),
            r.getComment(),
            r.getProduct().getId(),
            r.getUser().getId(),
            userName, // <-- KULLANICI ADI EKLENDİ
            r.getCreatedAt()
        );
    }
}
