package com.hotel.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.hotel.entity.ReviewDetailsEntity;

public interface ReviewRepository extends JpaRepository<ReviewDetailsEntity, Integer> {
	 
	 @Query("SELECT AVG(r.rating) FROM ReviewDetailsEntity r")
	 public Double findOverallAverageRating();
	 @Modifying
	 @Transactional
	 @Query("update ReviewDetailsEntity rde set rde.rating = :rating where rde.review_id = :id")
	 public long updateRatingByUsing_Id(@Param("rating") int rating, @Param("id") int id);
	 
	 @Query("SELECT r FROM ReviewDetailsEntity r WHERE r.review_date = :reviewDate")
	 Page<ReviewDetailsEntity> findPageByReviewDate(@Param("reviewDate") LocalDate reviewDate, Pageable pageable);
	 
	 @Query("SELECT r FROM ReviewDetailsEntity r WHERE r.review_id = :reviewId")
	 Optional<ReviewDetailsEntity> findByReviewId(@Param("reviewId") int reviewId);

	 @Query("SELECT r FROM ReviewDetailsEntity r WHERE r.reservation.reservationId = :reservationId")
	 Page<ReviewDetailsEntity> findPageByReservationId(@Param("reservationId") int reservationId,
			 Pageable pageable);
	 
	 Page<ReviewDetailsEntity> findAll(Pageable pageable);
	 @Query("SELECT r FROM ReviewDetailsEntity r WHERE r.rating = :rating")
	 Page<ReviewDetailsEntity> findByRating(@Param("rating") int rating, Pageable pageable);
	 
	 @Query("SELECT r FROM ReviewDetailsEntity r WHERE r.rating >= :givenRating")
	 Page<ReviewDetailsEntity> findReviewsAboveGivenRating(@Param("givenRating") int given_rating,
			 Pageable pageable);
	 
	 //No of ratings for each review
	 @Query("SELECT r.rating, COUNT(r) FROM ReviewDetailsEntity r GROUP BY r.rating ORDER BY r.rating")
	 List<Object[]> findCountOfEachRating();

	 // Find reviews by guest name through the reservation relationship (case-insensitive, partial match)
	 @Query("SELECT r FROM ReviewDetailsEntity r WHERE LOWER(r.reservation.guest_name) LIKE LOWER(CONCAT('%', :guestName, '%'))")
	 Page<ReviewDetailsEntity> findByGuestName(@Param("guestName") String guestName, Pageable pageable);

	 // Get top rated room types with avg rating >= minRating
	 @Query("SELECT r.reservation.room.roomType.type_name, AVG(r.rating), COUNT(r) " +
	        "FROM ReviewDetailsEntity r " +
	        "GROUP BY r.reservation.room.roomType.type_name " +
	        "HAVING AVG(r.rating) >= :minRating " +
	        "ORDER BY AVG(r.rating) DESC")
	 List<Object[]> findTopRatedRoomTypes(@Param("minRating") double minRating);
}
