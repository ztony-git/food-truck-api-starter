package com.pluralsight.foodtruck.service;

import com.pluralsight.foodtruck.models.Review;
import com.pluralsight.foodtruck.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public List<Review> getAll() {
        return reviewRepository.findAll();
    }

    public Review getById(int id) {
        return reviewRepository.findById(id).orElse(null);
    }

    public List<Review> search(Integer truckId, Integer userId, Integer rating, String comment) {
        List<Review> reviews = getAll();

        return reviews.stream()
                .filter(review -> truckId == null || review.getTruckId() == truckId)
                .filter(review -> userId == null || review.getUserId() == userId)
                .filter(review -> rating == null || review.getRating() == rating)
                .filter(review -> comment == null || review.getComment().equalsIgnoreCase(comment))
                .collect(Collectors.toList());
    }

    public List<Review> getByTruckId(int truckId) {
        return reviewRepository.findByTruckId(truckId);
    }

    public Review create(Review review) {
        review.setReviewId(0);
        return reviewRepository.save(review);
    }
}
