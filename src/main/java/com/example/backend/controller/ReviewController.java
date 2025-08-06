package com.example.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.example.backend.dto.ReviewDto;
import com.example.backend.entity.Review;
import com.example.backend.entity.User;
import com.example.backend.service.ReviewService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products/{productId}/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    /**
     * GÜVENLİ VE DOĞRU create metodu:
     * POST /api/products/{productId}/reviews
     */
    @PostMapping
    public ResponseEntity<ReviewDto> create(
            @PathVariable Long productId,
            @RequestBody ReviewDto requestDto,
            @AuthenticationPrincipal User currentUser // Spring Security, token'dan kullanıcıyı buraya atar
    ) {
        if (currentUser == null) {
            // Bu normalde interceptor/filter tarafından yakalanır ama ek bir güvence.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Yeni, güvenli servis metodunu çağırıyoruz
        Review savedReview = reviewService.save(
            productId,
            currentUser.getId(), // Güvenli şekilde o anki kullanıcının ID'sini alıyoruz
            requestDto.rating(),
            requestDto.comment()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toDto(savedReview)); // DTO'ya çevirip döndür
    }


    /**
     * Bir ürünün tüm review’lerini listelemek:
     * GET /api/products/{productId}/reviews
     */
    @GetMapping
    public ResponseEntity<List<ReviewDto>> listByProduct(
            @PathVariable Long productId) {

        List<ReviewDto> reviews = reviewService.findByProductId(productId);
        return ResponseEntity.ok(reviews);
    }

    /**
     * Entity → DTO dönüşümü. Kullanıcı adını da ekliyor.
     */
    private ReviewDto toDto(Review r) {
        // Kullanıcı adını User entity'sinden alıyoruz.
        String userName = (r.getUser() != null) ? r.getUser().getFirstName() : "Anonymous"; // veya getUsername()
        return new ReviewDto(
            r.getId(),
            r.getRating(),
            r.getComment(),
            r.getProduct().getId(),
            r.getUser().getId(),
            userName, // <-- KULLANICI ADI
            r.getCreatedAt()
        );
    }
}
