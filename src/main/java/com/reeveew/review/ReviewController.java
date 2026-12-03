package com.reeveew.review;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    public record CreateReviewRequest(
            @NotNull Nota nota,
            @NotBlank String avaliacao
    ) {}

    public record UpdateReviewContentRequest(
            @NotBlank String content
    ) {}

    @PostMapping("/pokemons/{dexNumber}/reviews")
    public ResponseEntity<ReviewResponse> createReview(@PathVariable Integer dexNumber, @Valid @RequestBody CreateReviewRequest request) {
        ReviewResponse created = reviewService.createReview(dexNumber, request.nota(), request.avaliacao());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/pokemons/{dexNumber}/reviews")
    public ResponseEntity<List<Review>> getReviewsByPokemon(@PathVariable Integer dexNumber) {
        List<Review> reviews = reviewService.getReviewsByPokemonDexNumber(dexNumber);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/reviews/{reviewId}")
    public ResponseEntity<Review> getReviewById(@PathVariable Long reviewId) {
        return ResponseEntity.ok(reviewService.getReviewById(reviewId));
    }

    @PatchMapping("/reviews/{reviewId}")
    public ResponseEntity<Review> updateContent(
            @PathVariable Long reviewId,
            @Valid @RequestBody UpdateReviewContentRequest request
    ) {
        Review updated = reviewService.mudarConteudo(reviewId, request.content());
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long reviewId) {
        reviewService.deletarReview(reviewId);
        return ResponseEntity.noContent().build();
    }
}