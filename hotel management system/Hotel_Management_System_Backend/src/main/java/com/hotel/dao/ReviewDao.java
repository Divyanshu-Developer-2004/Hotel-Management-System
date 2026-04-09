package com.hotel.dao;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.hotel.dto.RatingCountDto;
import com.hotel.entity.ReviewDetailsEntity;
import com.hotel.repository.ReviewRepository;

@Repository
public class ReviewDao {

	@Autowired
	private ReviewRepository review_repo;
	
	public Page<ReviewDetailsEntity> getAllReview(Pageable pageable) {
		return review_repo.findAll(pageable);
	}	

	public Optional<ReviewDetailsEntity> getReviewByID(int id) {
		return review_repo.findById(id);
	}

	public Page<ReviewDetailsEntity> getReviewsByReservationId(int res_id, Pageable pageable) {
		return review_repo.findPageByReservationId(res_id, pageable);
	}

	public ReviewDetailsEntity addReview(ReviewDetailsEntity rde) {
		return review_repo.save(rde);
	}

	public Double getAverageRating() {
		return review_repo.findOverallAverageRating();
	}

	public long updateRatingById(int rating, int id) {
		return review_repo.updateRatingByUsing_Id(rating, id);
	}
	
	public Page<ReviewDetailsEntity> getReviewsByReviewDate(LocalDate date, Pageable pageable) {
		return review_repo.findPageByReviewDate(date, pageable);
	}
   
   
	public Page<ReviewDetailsEntity> getReviewByrating(int rating, Pageable pageable) {
		return review_repo.findByRating(rating, pageable);
	}
	

	public Optional<ReviewDetailsEntity> getReservationByReviewId(int reviewId) {
		return review_repo.findByReviewId(reviewId);
	}

	public Page<ReviewDetailsEntity> findReviewsAboveTheRating(int given_rating, Pageable pageable) {
		return review_repo.findReviewsAboveGivenRating(given_rating, pageable);
	}

	public List<RatingCountDto> findCountOfEachRating() {
		List<Object[]> results = review_repo.findCountOfEachRating();
		List<RatingCountDto> ratingCounts = new ArrayList<>();

		for (Object[] row : results) {
			int rating = (int) row[0];
			long count = (long) row[1];
			ratingCounts.add(new RatingCountDto(rating, count));
		}

		return ratingCounts;
	}

	public Page<ReviewDetailsEntity> getReviewsByGuestName(String guestName, Pageable pageable) {
		return review_repo.findByGuestName(guestName, pageable);
	}

	public List<Object[]> getTopRatedRoomTypes(double minRating) {
		return review_repo.findTopRatedRoomTypes(minRating);
	}

}
