package com.hotel.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.dto.ReviewDetails;
import com.hotel.services.ReviewService;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
	
	@Autowired
	private ReviewService review_service;
	
    @GetMapping("/getAllReviews")
    public ResponseEntity<?> getAllReviews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return review_service.getAllReview(page, size);
    }
	
	@GetMapping("/getReviewByID/{id}")
	public ResponseEntity<?> getReviewByID(@PathVariable("id") int id) {
		return review_service.getReviewByID(id);
	}
	
	@GetMapping("/getReviewForReservation/{res_id}")
	public ResponseEntity<?> getReviewForReservation(
			@PathVariable("res_id") int res_id,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return review_service.getReviewsByReservationId(res_id, page, size);
	}
	
	@GetMapping("/getAverageRating")
	public ResponseEntity<?> getAverageRating() {
		return review_service.getAverageRating();
	}
	
	@PostMapping("/addReview")
	public void addReview(@RequestBody ReviewDetails reviewDetails) {
		review_service.addReview(reviewDetails);
	}
	
    @PutMapping("/updateRatingByID/{id}/{rating}")
    public ResponseEntity<?> updateRatingById(@PathVariable("id") int id, @PathVariable("rating") int rating) {
        return review_service.updateRatingById(rating, id);
    }
    
    @GetMapping("/getReviewByReviewDate/{date}")
    public ResponseEntity<?> getReviewByReviewDate(
    		@PathVariable("date") String date,
    		@RequestParam(defaultValue = "0") int page,
    		@RequestParam(defaultValue = "10") int size) {
    	return review_service.getReviewByUsingReviewDate(date, page, size);
    }
	@GetMapping("/getRoomNumberByReviewID/{id}")
	public ResponseEntity<?> getRoomNumberByReviewID(@PathVariable("id") int id) {
		return review_service.getRoomNumberByReviewID(id);
	}

    @GetMapping("/getReservationDetailsByReviewId/{id}")
    public ResponseEntity<?> getReservationDetailsByReview(@PathVariable("id") int id) {
    	return review_service.getReservationByReviewId(id);
    }
    
    @GetMapping("/getReviewByRating/{rating}")
    public ResponseEntity<?> getReviewByRating(
            @PathVariable("rating") int rating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return review_service.getReviewByRating(rating, page, size);
    }

    @GetMapping("/getReviewsAboveRating/{min_rating}")
    public ResponseEntity<?> getReservationAboveGivenRating(
            @PathVariable("min_rating") int min_rating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return review_service.getReviewsAboveGivenRating(min_rating, page, size);
    }
    
    @GetMapping("/getReviewCountByRating")
    public ResponseEntity<?> getReviewCountByRating() {
        return review_service.getReviewCountByRating();
    }
    
    @GetMapping("/getReviewsByGuestName")
    public ResponseEntity<?> getReviewsByGuestName(
    		@RequestParam("guestName") String guestName,
    		@RequestParam(defaultValue = "0") int page,
    		@RequestParam(defaultValue = "10") int size) {
    	return review_service.getReviewsByGuestName(guestName, page, size);
    }
    
    @GetMapping("/getTopRatedRoomTypes/{minRating}")
    public ResponseEntity<?> getTopRatedRoomTypes(@PathVariable("minRating") int minRating) {
    	return review_service.getTopRatedRoomTypes(minRating);
    }
}
