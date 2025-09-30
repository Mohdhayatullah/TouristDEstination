package org.tourist.service;


import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.tourist.dto.DestinationDto;
import org.tourist.dto.LoginDto;
import org.tourist.dto.ReviewDto;
import org.tourist.dto.SignUpDto;
import org.tourist.entity.Destination;
import org.tourist.entity.Review;
import org.tourist.repository.DestinationRepository;
import org.tourist.repository.ReviewRepository;
import org.tourist.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewService {


    private final ReviewRepository reviewRepo;
    private final DestinationRepository destinationRepo;
    private final AuthService authService;
    private final ModelMapper modelMapper;



    // Get all reviews for a destination
    public List<ReviewDto> getReviewsByDestination(Long destId) {
        Destination destination = destinationRepo.findById(destId).orElseThrow();
        DestinationDto destinationDto = modelMapper.map(destination, DestinationDto.class);
        if(destinationDto.getReviews() != null){
            ReviewDto reviewDto = new ReviewDto();
            reviewDto.setRating(0);
            reviewDto.setCommit("NO Review");
            List<Review> listReview = new ArrayList<>();
            return List.of(reviewDto);
        }
        List<Review> reviews = reviewRepo.findByDestination(destination);
        return reviews.stream()
                .map(x-> modelMapper.map(x,ReviewDto.class)).toList();
    }

    // Add review (only logged in user)
    @Transactional
    public ReviewDto addReview(Long destId, int rating, String comment) {
        Destination destination = destinationRepo.findById(destId).orElseThrow();
        DestinationDto destinationDto = modelMapper.map(destination,DestinationDto.class);
        SignUpDto currentUser = authService.getCurrentUser(); // from JWT user

        ReviewDto review = new ReviewDto();
        review.setRating(rating);
        review.setCommit(comment);
        review.setUserId(currentUser.getId());
        review.setUserName(currentUser.getName());
        review.setCreatedAt(LocalDateTime.now());
//        review.setDestination(destination.getName());
        Review save = modelMapper.map(review,Review.class);
        reviewRepo.save(save);

        // update destination rating stats
        List<Review> reviews = reviewRepo.findByDestination(destination);
        List<ReviewDto> listReview = reviews.stream().map(z-> modelMapper.map(z,ReviewDto.class)).toList();

        double avg = listReview.stream()
                .mapToInt(ReviewDto::getRating)
                .average()
                .orElse(0);
        destination.setAverageRating(avg);
        destination.setReviewCount(listReview.size());

//        Destination newD = modelMapper.map(destinationDto, Destination.class);
        destinationRepo.save(destination);
        return modelMapper.map(review,ReviewDto.class);
    }

    // Update review
    public ReviewDto updateReview(Long reviewId, String comment, int rating) {
        Optional<Review> review = reviewRepo.findById(reviewId);
        ReviewDto newReview = modelMapper.map(review,ReviewDto.class);
        SignUpDto user = authService.getCurrentUser();

        // only review owner can update
        if(!newReview.getUserId().equals(user.getId())) {
            throw new RuntimeException("You cannot edit someone else's review!");
        }

        newReview.setCommit(comment);
        newReview.setRating(rating);
        Review reviewDto = reviewRepo.save(modelMapper.map(newReview,Review.class));
        return modelMapper.map(reviewDto,ReviewDto.class);
    }

    // Delete review
    public void deleteReview(Long reviewId) {
        ReviewDto review = modelMapper.map(reviewRepo.findById(reviewId).orElseThrow(),ReviewDto.class);
        SignUpDto user = authService.getCurrentUser();
        if(!review.getUserId().equals(user.getId())) {
            throw new RuntimeException("You cannot delete this review!");
        }
        reviewRepo.delete(modelMapper.map(review,Review.class));
    }

    // Featured reviews for homepage
    public List<ReviewDto> getFeaturedReviews() {
        List<Review> all = reviewRepo.findAll();
        return all.stream()
                .map(x -> modelMapper.map(x,ReviewDto.class))
                .limit(6) // pick 6 for front page — could randomize
                .toList();
    }
}
