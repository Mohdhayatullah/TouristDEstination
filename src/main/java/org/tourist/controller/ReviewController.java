package org.tourist.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.tourist.dto.ReviewDto;
import org.tourist.service.ReviewService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/review")
@CrossOrigin(origins = "http://127.0.0.1:5500")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    // Get reviews by destination
    @GetMapping("/destinations/{id}/reviews")
    public List<ReviewDto> getReviews(@PathVariable Long id) {
        return reviewService.getReviewsByDestination(id);
    }

    // Add review to destination
    @PostMapping("/destinations/{id}/reviews")
    public ReviewDto addReview(@PathVariable Long id, @RequestBody ReviewDto req) {
        return reviewService.addReview(id, req.getRating(), req.getCommit());
    }

    // Update
    @PutMapping("/reviews/{id}")
    public ReviewDto updateReview(@PathVariable Long id, @RequestBody ReviewDto req) {
        return reviewService.updateReview(id, req.getCommit(), req.getRating());
    }

    // Delete
    @DeleteMapping("/reviews/{id}")
    public String deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return "Review deleted";
    }

    // Featured reviews for homepage carousel
    @GetMapping("/reviews/featured")
    public List<ReviewDto> featured() {
        return reviewService.getFeaturedReviews();
    }

}
