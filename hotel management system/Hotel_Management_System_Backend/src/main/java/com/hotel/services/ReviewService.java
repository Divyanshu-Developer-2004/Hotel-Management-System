package com.hotel.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.JpaSort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.hotel.dao.ReservationDao;
import com.hotel.dao.ReviewDao;
import com.hotel.dto.RatingCountDto;
import com.hotel.dto.ReservationDto;
import com.hotel.dto.ReviewDetails;
import com.hotel.dto.ReviewPageResponse;
import com.hotel.dto.TopRatedRoomTypeDto;
import com.hotel.entity.ReservationDetailsEntity;
import com.hotel.entity.ReviewDetailsEntity;
import com.hotel.exceptions.IdNotFoundInDbException;
import com.hotel.exceptions.InvalidIdException;
import com.hotel.exceptions.ResourceNotFoundException;
import com.hotel.exceptions.review.InvalidRatingException;
import com.hotel.exceptions.review.InvalidReservationIdException;
import com.hotel.exceptions.review.NoReviewDataException;

@Service
public class ReviewService {

	@Autowired
	private ReviewDao review_dao;

	@Autowired
	private ReservationDao reservation_dao;

	@Autowired
	private ModelMapper mapper;
	
    public ResponseEntity<?> getAllReview(int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(safePage, safeSize,
                JpaSort.unsafe(Sort.Direction.DESC, "review_id"));
        Page<ReviewDetailsEntity> reviews = review_dao.getAllReview(pageable);

        if (reviews.getTotalElements() == 0) {
            throw new NoReviewDataException("There is no Data");
        }

        int totalPages = reviews.getTotalPages();
        if (safePage >= totalPages) {
            int lastPage = Math.max(0, totalPages - 1);
            pageable = PageRequest.of(lastPage, safeSize,
                    JpaSort.unsafe(Sort.Direction.DESC, "review_id"));
            reviews = review_dao.getAllReview(pageable);
        }

        List<ReviewDetails> dtos = reviews.getContent().stream()
            .map(review -> {
                ReviewDetails dto = mapper.map(review, ReviewDetails.class);
                dto.setReservationId(review.getReservation() != null
                    ? review.getReservation().getReservationId()
                    : -1);
                return dto;
            })
            .collect(Collectors.toList());

        ReviewPageResponse body = new ReviewPageResponse(
                dtos,
                reviews.getNumber(),
                reviews.getSize(),
                reviews.getTotalPages(),
                reviews.getTotalElements());
        return new ResponseEntity<>(body, HttpStatus.FOUND);
    }

	public ResponseEntity<ReviewDetails> getReviewByID(int id) {
		Optional<ReviewDetailsEntity> rde_wrapper = review_dao.getReviewByID(id);

		// Condition Checking
		// id checking
		if (id < 0) {
			throw new InvalidIdException("ID Should be poitive integer....");
		}
		// Checking Review ID present in DB or not
		if (rde_wrapper.isEmpty()) {
			throw new IdNotFoundInDbException("Review Not Found...Please check by another Review ID...");
		}
		//

		ReviewDetailsEntity rde = rde_wrapper.get();
		ReviewDetails rd = mapper.map(rde, ReviewDetails.class);
		rd.setReservationId(rde.getReservation().getReservationId());
		return new ResponseEntity<ReviewDetails>(rd, HttpStatus.FOUND);
	}
	
	public ResponseEntity<?> getReviewsByReservationId(int res_id, int page, int size) {
		if (res_id < 0) {
			throw new InvalidIdException("ID Should be poitive integer....");
		}
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize,
				JpaSort.unsafe(Sort.Direction.DESC, "review_id"));
		Page<ReviewDetailsEntity> reviews = review_dao.getReviewsByReservationId(res_id, pageable);

		if (reviews.getTotalElements() == 0) {
			throw new IdNotFoundInDbException("Review Not Found...Please check by another Reservation ID...");
		}

		int totalPages = reviews.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize,
					JpaSort.unsafe(Sort.Direction.DESC, "review_id"));
			reviews = review_dao.getReviewsByReservationId(res_id, pageable);
		}

		List<ReviewDetails> dtos = reviews.getContent().stream()
				.map(review -> {
					ReviewDetails dto = mapper.map(review, ReviewDetails.class);
					dto.setReservationId(review.getReservation() != null
							? review.getReservation().getReservationId()
							: -1);
					return dto;
				})
				.collect(Collectors.toList());

		ReviewPageResponse body = new ReviewPageResponse(
				dtos,
				reviews.getNumber(),
				reviews.getSize(),
				reviews.getTotalPages(),
				reviews.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}

	public ResponseEntity<Double> getAverageRating() {
		return new ResponseEntity<Double>(review_dao.getAverageRating(), HttpStatus.FOUND);
	}

	public ResponseEntity<?> addReview(ReviewDetails reviewDetails) {
		// Condition Checking
		if (reviewDetails.getRating() < 0 || reviewDetails.getRating() > 5) {
			throw new InvalidRatingException("Given Rating is Invalid...Please Give Rating in range 0-5");
		}
		if (reviewDetails.getReservationId() < 0) {
			throw new InvalidIdException("Reservation ID shoud be positive Integer");
		}
		if (reservation_dao.getReservationById(reviewDetails.getReservationId()).isEmpty()) {
			throw new InvalidReservationIdException("There is no such Reservation in DB.....");
		}

		ReviewDetailsEntity review = mapper.map(reviewDetails, ReviewDetailsEntity.class);

		// manually set the reservation using the id
		ReservationDetailsEntity reservation = new ReservationDetailsEntity();
		reservation.setReservationId(reviewDetails.getReservationId());
		review.setReservation(reservation);

		review_dao.addReview(review);
		return ResponseEntity.ok("Review added successfully");
	}

	public ResponseEntity<?> updateRatingById(int rating, int id) {
            long result = review_dao.updateRatingById(rating, id);
            if(id < 0) {
            	throw new InvalidIdException("id not found");
            }
            if (result == 0) {
            	throw new IdNotFoundInDbException("id not found in db");
            }
            return new ResponseEntity<Long>(result,HttpStatus.ACCEPTED);
        
    }
	
	public ResponseEntity<?> getReviewByUsingReviewDate(String date, int page, int size) {
		LocalDate parsedDate = LocalDate.parse(date);
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize,
				JpaSort.unsafe(Sort.Direction.DESC, "review_id"));
		Page<ReviewDetailsEntity> reviews = review_dao.getReviewsByReviewDate(parsedDate, pageable);

		if (reviews.getTotalElements() == 0) {
			throw new IdNotFoundInDbException("No reviews found for date: " + date);
		}

		int totalPages = reviews.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize,
					JpaSort.unsafe(Sort.Direction.DESC, "review_id"));
			reviews = review_dao.getReviewsByReviewDate(parsedDate, pageable);
		}

		List<ReviewDetails> dtos = reviews.getContent().stream()
				.map(entity -> {
					ReviewDetails dto = mapper.map(entity, ReviewDetails.class);
					dto.setReservationId(entity.getReservation() != null
							? entity.getReservation().getReservationId()
							: -1);
					return dto;
				})
				.collect(Collectors.toList());

		ReviewPageResponse body = new ReviewPageResponse(
				dtos,
				reviews.getNumber(),
				reviews.getSize(),
				reviews.getTotalPages(),
				reviews.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);

	}

	public ResponseEntity<?> getReservationByReviewId(int reviewId) {

		ReviewDetailsEntity entity = review_dao.getReservationByReviewId(reviewId)
				.orElseThrow(() -> new IdNotFoundInDbException("Review not found for ID: " + reviewId));

		// Mapping from entity.getReservation() → ReservationDto fields
		ReservationDto dto = new ReservationDto();
		dto.setReservation_id(entity.getReservation().getReservationId());
		dto.setGuest_name(entity.getReservation().getGuest_name());
		dto.setGuest_email(entity.getReservation().getGuest_email());
		dto.setGuest_phone(entity.getReservation().getGuest_phone());
		dto.setCheck_in_date(entity.getReservation().getCheck_in_date());
		dto.setCheck_out_date(entity.getReservation().getCheck_out_date());
		dto.setRoom_id(entity.getReservation().getRoom().getRoom_id());

		return new ResponseEntity<>(dto, HttpStatus.FOUND);
	}

	public ResponseEntity<Integer> getRoomNumberByReviewID(int id) {
		Optional<ReviewDetailsEntity> rde_wrapper = review_dao.getReviewByID(id);

		// Condition Checking
		// id checking
		if (id < 0) {
			throw new InvalidIdException("ID Should be poitive integer....");
		}
		// Checking Review ID present in DB or not
		if (rde_wrapper.isEmpty()) {
			throw new IdNotFoundInDbException("Review Not Found...Please check by another Review ID...");
		}
		//

		ReviewDetailsEntity rde = rde_wrapper.get();
		return new ResponseEntity<Integer>(rde.getReservation().getRoom().getRoom_number(), HttpStatus.FOUND);
	}

	public ResponseEntity<?> getReviewsAboveGivenRating(int given_rating, int page, int size) {
		if (given_rating < 0 || given_rating > 5) {
			throw new InvalidRatingException("Min rating must be between 0 and 5.");
		}
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize,
				JpaSort.unsafe(Sort.Direction.DESC, "review_id"));
		Page<ReviewDetailsEntity> reviews = review_dao.findReviewsAboveTheRating(given_rating, pageable);

		if (reviews.getTotalElements() == 0) {
			throw new NoReviewDataException("No reviews found above rating " + given_rating);
		}

		int totalPages = reviews.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize,
					JpaSort.unsafe(Sort.Direction.DESC, "review_id"));
			reviews = review_dao.findReviewsAboveTheRating(given_rating, pageable);
		}

		List<ReviewDetails> dtos = reviews.getContent().stream()
				.map(review -> {
					ReviewDetails dto = mapper.map(review, ReviewDetails.class);
					dto.setReservationId(review.getReservation() != null
							? review.getReservation().getReservationId()
							: -1);
					return dto;
				})
				.collect(Collectors.toList());

		ReviewPageResponse body = new ReviewPageResponse(
				dtos,
				reviews.getNumber(),
				reviews.getSize(),
				reviews.getTotalPages(),
				reviews.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}

	public ResponseEntity<?> getReviewCountByRating() {
		List<RatingCountDto> result = review_dao.findCountOfEachRating();

		if (result.isEmpty()) {
			throw new ResourceNotFoundException("No reviews found");
		}

		return new ResponseEntity<>(result, HttpStatus.FOUND);
	}
	
	public ResponseEntity<?> getReviewByRating(int rating, int page, int size) {
		if (rating < 0 || rating > 5) {
			throw new InvalidRatingException("Rating must be between 0 and 5.");
		}
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize,
				JpaSort.unsafe(Sort.Direction.DESC, "review_id"));
		Page<ReviewDetailsEntity> reviews = review_dao.getReviewByrating(rating, pageable);

		if (reviews.getTotalElements() == 0) {
			throw new NoReviewDataException("No reviews found for the given rating");
		}

		int totalPages = reviews.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize,
					JpaSort.unsafe(Sort.Direction.DESC, "review_id"));
			reviews = review_dao.getReviewByrating(rating, pageable);
		}

		List<ReviewDetails> dtos = reviews.getContent().stream()
				.map(entity -> {
					ReviewDetails dto = mapper.map(entity, ReviewDetails.class);
					dto.setReservationId(entity.getReservation() != null
							? entity.getReservation().getReservationId()
							: -1);
					return dto;
				})
				.collect(Collectors.toList());

		ReviewPageResponse body = new ReviewPageResponse(
				dtos,
				reviews.getNumber(),
				reviews.getSize(),
				reviews.getTotalPages(),
				reviews.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}

	// API 1: Get Reviews by Guest Name
	public ResponseEntity<?> getReviewsByGuestName(String guestName, int page, int size) {
		if (guestName == null || guestName.trim().isEmpty()) {
			throw new InvalidIdException("Guest name cannot be empty");
		}

		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize,
				JpaSort.unsafe(Sort.Direction.DESC, "review_id"));
		Page<ReviewDetailsEntity> reviews = review_dao.getReviewsByGuestName(guestName, pageable);

		if (reviews.getTotalElements() == 0) {
			throw new NoReviewDataException("No reviews found for guest: " + guestName);
		}

		int totalPages = reviews.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize,
					JpaSort.unsafe(Sort.Direction.DESC, "review_id"));
			reviews = review_dao.getReviewsByGuestName(guestName, pageable);
		}

		List<ReviewDetails> dtos = reviews.getContent().stream()
				.map(review -> {
					ReviewDetails dto = mapper.map(review, ReviewDetails.class);
					dto.setReservationId(review.getReservation() != null
							? review.getReservation().getReservationId()
							: -1);
					return dto;
				})
				.collect(Collectors.toList());

		ReviewPageResponse body = new ReviewPageResponse(
				dtos,
				reviews.getNumber(),
				reviews.getSize(),
				reviews.getTotalPages(),
				reviews.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}

	// API 3: Get Top Rated Room Types
	public ResponseEntity<?> getTopRatedRoomTypes(int minRating) {
		if (minRating < 0 || minRating > 5) {
			throw new InvalidRatingException("Minimum rating must be between 0 and 5.");
		}

		List<Object[]> results = review_dao.getTopRatedRoomTypes(minRating);

		if (results.isEmpty()) {
			throw new NoReviewDataException("No room types found with average rating >= " + minRating);
		}

		List<TopRatedRoomTypeDto> dtos = results.stream().map(row -> {
			TopRatedRoomTypeDto dto = new TopRatedRoomTypeDto();
			dto.setTypeName((String) row[0]);
			dto.setAverageRating(((Number) row[1]).doubleValue());
			dto.setReviewCount(((Number) row[2]).longValue());
			return dto;
		}).collect(Collectors.toList());

		return new ResponseEntity<>(dtos, HttpStatus.FOUND);
	}
}
