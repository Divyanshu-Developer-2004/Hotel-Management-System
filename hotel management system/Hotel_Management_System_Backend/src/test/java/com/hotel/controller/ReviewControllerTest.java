package com.hotel.controller;

import com.hotel.dto.ReviewDetails;
import com.hotel.exceptions.review.InvalidRatingException;
import com.hotel.exceptions.review.InvalidReservationIdException;
import com.hotel.exceptions.review.NoReviewDataException;
import com.hotel.services.ReviewService;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReviewController.class)
class ReviewControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ReviewService reviewService;

	@Autowired
	private ObjectMapper objectMapper;

	private ReviewDetails sampleReview;

	@BeforeEach
	void setUp() {
		sampleReview = new ReviewDetails(5, "Excellent stay!", LocalDate.of(2025, 3, 20), 1);
	}

	@Nested
	@DisplayName("GET /api/reviews/getAllReviews")
	class GetAllReviews {

		@Test
		@DisplayName("default pagination should return 200")
		void defaultPagination_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("all reviews")).when(reviewService).getAllReview(0, 10);

			mockMvc.perform(get("/api/reviews/getAllReviews")).andExpect(status().isOk());

			verify(reviewService).getAllReview(0, 10);
		}

		@Test
		@DisplayName("custom pagination should forward params to service")
		void customPagination_shouldForwardParams() throws Exception {
			doReturn(ResponseEntity.ok("reviews page 2")).when(reviewService).getAllReview(2, 5);

			mockMvc.perform(get("/api/reviews/getAllReviews").param("page", "2").param("size", "5"))
					.andExpect(status().isOk());

			verify(reviewService).getAllReview(2, 5);
		}

		// NoReviewDataException → GlobalExceptionHandler → 404.

		@Test
		@DisplayName("empty review table should return 404 (NoReviewDataException)")
		void emptyTable_shouldReturn404() throws Exception {
			when(reviewService.getAllReview(0, 10)).thenThrow(new NoReviewDataException("No review data found"));

			mockMvc.perform(get("/api/reviews/getAllReviews")).andExpect(status().isNotFound());
		}
	}

	// GET /api/reviews/getReviewByID/{id}

	@Nested
	@DisplayName("GET /api/reviews/getReviewByID/{id}")
	class GetReviewByID {

		@Test
		@DisplayName("valid id should return 200 with review")
		void validId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok(sampleReview)).when(reviewService).getReviewByID(1);

			mockMvc.perform(get("/api/reviews/getReviewByID/1")).andExpect(status().isOk());

			verify(reviewService).getReviewByID(1);
		}

		// NoReviewDataException when ID not found → 404.

		@Test
		@DisplayName("non-existent id should return 404 (NoReviewDataException)")
		void nonExistentId_shouldReturn404() throws Exception {
			when(reviewService.getReviewByID(999)).thenThrow(new NoReviewDataException("Review 999 not found"));

			mockMvc.perform(get("/api/reviews/getReviewByID/999")).andExpect(status().isNotFound());
		}

		// Non-integer path variable → Spring type conversion → 400.

		@Test
		@DisplayName("non-numeric id should return 400")
		void nonNumericId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/reviews/getReviewByID/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(reviewService);
		}
	}

	// GET /api/reviews/getReviewForReservation/{res_id}

	@Nested
	@DisplayName("GET /api/reviews/getReviewForReservation/{res_id}")
	class GetReviewForReservation {

		@Test
		@DisplayName("valid reservation id should return 200")
		void validResId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("reviews for reservation 1")).when(reviewService).getReviewsByReservationId(1, 0,
					10);

			mockMvc.perform(get("/api/reviews/getReviewForReservation/1")).andExpect(status().isOk());

			verify(reviewService).getReviewsByReservationId(1, 0, 10);
		}

		// InvalidReservationIdException for non-existent reservation → 404.

		@Test
		@DisplayName("non-existent reservation id should return 404 (InvalidReservationIdException)")
		void nonExistentResId_shouldReturn404() throws Exception {
			when(reviewService.getReviewsByReservationId(eq(999), anyInt(), anyInt()))
					.thenThrow(new InvalidReservationIdException("Reservation 999 not found"));

			mockMvc.perform(get("/api/reviews/getReviewForReservation/999")).andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("non-numeric reservation id should return 400")
		void nonNumericResId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/reviews/getReviewForReservation/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(reviewService);
		}

		@Test
		@DisplayName("custom pagination should forward params")
		void customPagination_shouldForwardParams() throws Exception {
			doReturn(ResponseEntity.ok("reviews page 1")).when(reviewService).getReviewsByReservationId(1, 1, 5);

			mockMvc.perform(get("/api/reviews/getReviewForReservation/1").param("page", "1").param("size", "5"))
					.andExpect(status().isOk());
		}
	}

	// GET /api/reviews/getAverageRating

	@Nested
	@DisplayName("GET /api/reviews/getAverageRating")
	class GetAverageRating {

		@Test
		@DisplayName("should return 200 with average rating")
		void shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok(4.5)).when(reviewService).getAverageRating();

			mockMvc.perform(get("/api/reviews/getAverageRating")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("empty review table should return 404")
		void emptyTable_shouldReturn404() throws Exception {
			when(reviewService.getAverageRating()).thenThrow(new NoReviewDataException("No reviews to average"));

			mockMvc.perform(get("/api/reviews/getAverageRating")).andExpect(status().isNotFound());
		}
	}

	// POST /api/reviews/addReview

	@Nested
	@DisplayName("POST /api/reviews/addReview")
	class AddReview {

		@Test
		@DisplayName("valid body should return 200")
		void validBody_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("Review added successfully")).when(reviewService)
					.addReview(any(ReviewDetails.class));

			mockMvc.perform(post("/api/reviews/addReview").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(sampleReview))).andExpect(status().isOk());

			verify(reviewService).addReview(any(ReviewDetails.class));
		}

		// Rating out of range → InvalidRatingException → 400.

		@Test
		@DisplayName("out-of-range rating should return 400 (InvalidRatingException)")
		void outOfRangeRating_shouldReturn400() throws Exception {
			when(reviewService.addReview(any(ReviewDetails.class)))
					.thenThrow(new InvalidRatingException("Rating must be between 1 and 5"));

			ReviewDetails badReview = new ReviewDetails(10, "Bad rating", LocalDate.now(), 1);

			mockMvc.perform(post("/api/reviews/addReview").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(badReview))).andExpect(status().isBadRequest());
		}

		// Invalid reservationId → InvalidReservationIdException → 404.

		@Test
		@DisplayName("non-existent reservation id should return 404 (InvalidReservationIdException)")
		void nonExistentReservationId_shouldReturn404() throws Exception {
			when(reviewService.addReview(any(ReviewDetails.class)))
					.thenThrow(new InvalidReservationIdException("Reservation 999 does not exist"));

			ReviewDetails badReview = new ReviewDetails(4, "Good", LocalDate.now(), 999);

			mockMvc.perform(post("/api/reviews/addReview").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(badReview))).andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("missing body should return 400")
		void missingBody_shouldReturn400() throws Exception {
			mockMvc.perform(post("/api/reviews/addReview").contentType(MediaType.APPLICATION_JSON))
					.andExpect(status().isBadRequest());

			verifyNoInteractions(reviewService);
		}

		@Test
		@DisplayName("wrong content-type should return 415")
		void wrongContentType_shouldReturn415() throws Exception {
			mockMvc.perform(post("/api/reviews/addReview").contentType(MediaType.TEXT_PLAIN).content("bad data"))
					.andExpect(status().isUnsupportedMediaType());

			verifyNoInteractions(reviewService);
		}
	}

	// PUT /api/reviews/updateRatingByID/{id}/{rating}

	@Nested
	@DisplayName("PUT /api/reviews/updateRatingByID/{id}/{rating}")
	class UpdateRatingById {

		@Test
		@DisplayName("valid id and rating should return 200")
		void validUpdate_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("Rating updated")).when(reviewService).updateRatingById(5, 1);

			mockMvc.perform(put("/api/reviews/updateRatingByID/1/5")).andExpect(status().isOk());

			verify(reviewService).updateRatingById(5, 1);
		}

		// Review not found → NoReviewDataException → 404.

		@Test
		@DisplayName("non-existent review id should return 404")
		void nonExistentId_shouldReturn404() throws Exception {
			when(reviewService.updateRatingById(anyInt(), eq(999)))
					.thenThrow(new NoReviewDataException("Review 999 not found"));

			mockMvc.perform(put("/api/reviews/updateRatingByID/999/4")).andExpect(status().isNotFound());
		}

		// Rating > 5 → InvalidRatingException → 400.

		@Test
		@DisplayName("rating out of range (>5) should return 400 (InvalidRatingException)")
		void ratingOutOfRange_shouldReturn400() throws Exception {
			when(reviewService.updateRatingById(eq(10), anyInt()))
					.thenThrow(new InvalidRatingException("Rating must be 1-5"));

			mockMvc.perform(put("/api/reviews/updateRatingByID/1/10")).andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("non-numeric id should return 400")
		void nonNumericId_shouldReturn400() throws Exception {
			mockMvc.perform(put("/api/reviews/updateRatingByID/abc/3")).andExpect(status().isBadRequest());

			verifyNoInteractions(reviewService);
		}
	}

	// GET /api/reviews/getReviewByReviewDate/{date}

	@Nested
	@DisplayName("GET /api/reviews/getReviewByReviewDate/{date}")
	class GetReviewByReviewDate {

		@Test
		@DisplayName("valid date should return 200")
		void validDate_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("reviews on date")).when(reviewService).getReviewByUsingReviewDate("2023-03-25",
					0, 10);

			mockMvc.perform(get("/api/reviews/getReviewByReviewDate/2023-03-25")).andExpect(status().isOk());

			verify(reviewService).getReviewByUsingReviewDate("2023-03-25", 0, 10);
		}

		// Malformed date → DateTimeParseException → GlobalExceptionHandler → 400.

		@Test
		@DisplayName("malformed date should return 400")
		void malformedDate_shouldReturn400() throws Exception {
			when(reviewService.getReviewByUsingReviewDate(eq("bad-date"), anyInt(), anyInt()))
					.thenThrow(new java.time.format.DateTimeParseException("bad", "bad-date", 0));

			mockMvc.perform(get("/api/reviews/getReviewByReviewDate/bad-date")).andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("no reviews on date should return 404")
		void noReviewsOnDate_shouldReturn404() throws Exception {
			when(reviewService.getReviewByUsingReviewDate(eq("2030-01-01"), anyInt(), anyInt()))
					.thenThrow(new NoReviewDataException("No reviews on 2030-01-01"));

			mockMvc.perform(get("/api/reviews/getReviewByReviewDate/2030-01-01")).andExpect(status().isNotFound());
		}
	}

	// GET /api/reviews/getRoomNumberByReviewID/{id}

	@Nested
	@DisplayName("GET /api/reviews/getRoomNumberByReviewID/{id}")
	class GetRoomNumberByReviewID {

		@Test
		@DisplayName("valid review id should return 200 with room number")
		void validId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok(101)).when(reviewService).getRoomNumberByReviewID(1);

			mockMvc.perform(get("/api/reviews/getRoomNumberByReviewID/1")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("non-existent review id should return 404")
		void nonExistentId_shouldReturn404() throws Exception {
			when(reviewService.getRoomNumberByReviewID(999))
					.thenThrow(new NoReviewDataException("Review 999 not found"));

			mockMvc.perform(get("/api/reviews/getRoomNumberByReviewID/999")).andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("non-numeric id should return 400")
		void nonNumericId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/reviews/getRoomNumberByReviewID/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(reviewService);
		}
	}

	// GET /api/reviews/getReservationDetailsByReviewId/{id}

	@Nested
	@DisplayName("GET /api/reviews/getReservationDetailsByReviewId/{id}")
	class GetReservationDetailsByReviewId {

		@Test
		@DisplayName("valid review id should return 200 with reservation details")
		void validId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("reservation details for review 1")).when(reviewService)
					.getReservationByReviewId(1);

			mockMvc.perform(get("/api/reviews/getReservationDetailsByReviewId/1")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("non-existent review id should return 404")
		void nonExistentId_shouldReturn404() throws Exception {
			when(reviewService.getReservationByReviewId(999))
					.thenThrow(new NoReviewDataException("Review 999 not found"));

			mockMvc.perform(get("/api/reviews/getReservationDetailsByReviewId/999")).andExpect(status().isNotFound());
		}
	}

	// GET /api/reviews/getReviewByRating/{rating}

	@Nested
	@DisplayName("GET /api/reviews/getReviewByRating/{rating}")
	class GetReviewByRating {

		@Test
		@DisplayName("valid rating should return 200 with reviews")
		void validRating_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("5-star reviews")).when(reviewService).getReviewByRating(5, 0, 10);

			mockMvc.perform(get("/api/reviews/getReviewByRating/5")).andExpect(status().isOk());

			verify(reviewService).getReviewByRating(5, 0, 10);
		}

		// Rating out of range → InvalidRatingException → 400.

		@Test
		@DisplayName("invalid rating (>5) should return 400 (InvalidRatingException)")
		void invalidRating_shouldReturn400() throws Exception {
			when(reviewService.getReviewByRating(eq(6), anyInt(), anyInt()))
					.thenThrow(new InvalidRatingException("Rating must be between 1 and 5"));

			mockMvc.perform(get("/api/reviews/getReviewByRating/6")).andExpect(status().isBadRequest());
		}

		// Valid rating with no reviews → 404.

		@Test
		@DisplayName("no reviews for rating should return 404")
		void noReviewsForRating_shouldReturn404() throws Exception {
			when(reviewService.getReviewByRating(eq(2), anyInt(), anyInt()))
					.thenThrow(new NoReviewDataException("No reviews with rating 2"));

			mockMvc.perform(get("/api/reviews/getReviewByRating/2")).andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("non-numeric rating should return 400")
		void nonNumericRating_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/reviews/getReviewByRating/excellent")).andExpect(status().isBadRequest());

			verifyNoInteractions(reviewService);
		}
	}

	// GET /api/reviews/getReviewsAboveRating/{min_rating}

	@Nested
	@DisplayName("GET /api/reviews/getReviewsAboveRating/{min_rating}")
	class GetReviewsAboveRating {

		@Test
		@DisplayName("valid min_rating should return 200")
		void validMinRating_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("reviews above rating 4")).when(reviewService).getReviewsAboveGivenRating(4, 0,
					10);

			mockMvc.perform(get("/api/reviews/getReviewsAboveRating/4")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("min_rating > 5 should return 400 (InvalidRatingException)")
		void minRatingTooHigh_shouldReturn400() throws Exception {
			when(reviewService.getReviewsAboveGivenRating(eq(6), anyInt(), anyInt()))
					.thenThrow(new InvalidRatingException("Min rating cannot exceed 5"));

			mockMvc.perform(get("/api/reviews/getReviewsAboveRating/6")).andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("no reviews above min should return 404")
		void noReviewsAboveMin_shouldReturn404() throws Exception {
			when(reviewService.getReviewsAboveGivenRating(eq(5), anyInt(), anyInt()))
					.thenThrow(new NoReviewDataException("No reviews above that rating"));

			mockMvc.perform(get("/api/reviews/getReviewsAboveRating/5")).andExpect(status().isNotFound());
		}
	}

	// GET /api/reviews/getReviewCountByRating

	@Nested
	@DisplayName("GET /api/reviews/getReviewCountByRating")
	class GetReviewCountByRating {

		@Test
		@DisplayName("should return 200 with rating counts")
		void shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("review count by rating")).when(reviewService).getReviewCountByRating();

			mockMvc.perform(get("/api/reviews/getReviewCountByRating")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("empty table should return 404")
		void emptyTable_shouldReturn404() throws Exception {
			when(reviewService.getReviewCountByRating()).thenThrow(new NoReviewDataException("No review data"));

			mockMvc.perform(get("/api/reviews/getReviewCountByRating")).andExpect(status().isNotFound());
		}
	}

	// GET /api/reviews/getReviewsByGuestName

	@Nested
	@DisplayName("GET /api/reviews/getReviewsByGuestName")
	class GetReviewsByGuestName {

		@Test
		@DisplayName("known guest name should return 200")
		void knownGuest_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("John's reviews")).when(reviewService).getReviewsByGuestName("John", 0, 10);

			mockMvc.perform(get("/api/reviews/getReviewsByGuestName").param("guestName", "John"))
					.andExpect(status().isOk());

			verify(reviewService).getReviewsByGuestName("John", 0, 10);
		}

		// Missing required query param → Spring returns 400.

		@Test
		@DisplayName("missing guestName param should return 400")
		void missingParam_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/reviews/getReviewsByGuestName")).andExpect(status().isBadRequest());

			verifyNoInteractions(reviewService);
		}

		@Test
		@DisplayName("unknown guest name should return 404")
		void unknownGuest_shouldReturn404() throws Exception {
			when(reviewService.getReviewsByGuestName(eq("Unknown"), anyInt(), anyInt()))
					.thenThrow(new NoReviewDataException("No reviews by Unknown"));

			mockMvc.perform(get("/api/reviews/getReviewsByGuestName").param("guestName", "Unknown"))
					.andExpect(status().isNotFound());
		}
	}

	// GET /api/reviews/getTopRatedRoomTypes/{minRating}

	@Nested
	@DisplayName("GET /api/reviews/getTopRatedRoomTypes/{minRating}")
	class GetTopRatedRoomTypes {

		@Test
		@DisplayName("valid min rating should return 200")
		void validMinRating_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("top rated room types")).when(reviewService).getTopRatedRoomTypes(4);

			mockMvc.perform(get("/api/reviews/getTopRatedRoomTypes/4")).andExpect(status().isOk());

			verify(reviewService).getTopRatedRoomTypes(4);
		}

		@Test
		@DisplayName("min rating out of range should return 400 (InvalidRatingException)")
		void outOfRangeRating_shouldReturn400() throws Exception {
			when(reviewService.getTopRatedRoomTypes(7)).thenThrow(new InvalidRatingException("Rating must be 1-5"));

			mockMvc.perform(get("/api/reviews/getTopRatedRoomTypes/7")).andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("no room types at min rating should return 404")
		void noRoomTypesAtMinRating_shouldReturn404() throws Exception {
			when(reviewService.getTopRatedRoomTypes(5))
					.thenThrow(new NoReviewDataException("No room types with min rating 5"));

			mockMvc.perform(get("/api/reviews/getTopRatedRoomTypes/5")).andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("non-numeric min rating should return 400")
		void nonNumericRating_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/reviews/getTopRatedRoomTypes/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(reviewService);
		}
	}
}
