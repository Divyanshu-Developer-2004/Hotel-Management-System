package com.hotel.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.hotel.dao.ReservationDao;
import com.hotel.dao.ReviewDao;
import com.hotel.dto.RatingCountDto;
import com.hotel.dto.ReservationDto;
import com.hotel.dto.ReviewDetails;
import com.hotel.dto.ReviewPageResponse;
import com.hotel.dto.TopRatedRoomTypeDto;
import com.hotel.entity.ReservationDetailsEntity;
import com.hotel.entity.ReviewDetailsEntity;
import com.hotel.entity.RoomDetailsEntity;
import com.hotel.exceptions.IdNotFoundInDbException;
import com.hotel.exceptions.InvalidIdException;
import com.hotel.exceptions.ResourceNotFoundException;
import com.hotel.exceptions.review.InvalidRatingException;
import com.hotel.exceptions.review.InvalidReservationIdException;
import com.hotel.exceptions.review.NoReviewDataException;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

	@Mock
	private ReviewDao review_dao;

	@Mock
	private ReservationDao reservation_dao;

	@Spy
	private ModelMapper mapper = new ModelMapper();

	@InjectMocks
	private ReviewService reviewService;

	private static ReviewDetailsEntity reviewWithReservation(int reviewId, int reservationId) {
		RoomDetailsEntity room = new RoomDetailsEntity();
		room.setRoom_id(7);
		room.setRoom_number(101);
		ReservationDetailsEntity res = new ReservationDetailsEntity();
		res.setReservationId(reservationId);
		res.setGuest_name("Jane");
		res.setGuest_email("j@example.com");
		res.setGuest_phone("555");
		res.setCheck_in_date(LocalDate.of(2024, 1, 1));
		res.setCheck_out_date(LocalDate.of(2024, 1, 5));
		res.setRoom(room);
		ReviewDetailsEntity r = new ReviewDetailsEntity();
		r.setReview_id(reviewId);
		r.setRating(5);
		r.setComment("Great");
		r.setReview_date(LocalDate.of(2024, 2, 1));
		r.setReservation(res);
		return r;
	}

	@Test
	void getAllReview_whenEmpty_throwsNoReviewDataException() {
		Page<ReviewDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(review_dao.getAllReview(any(Pageable.class))).thenReturn(empty);

		NoReviewDataException ex = assertThrows(NoReviewDataException.class,
				() -> reviewService.getAllReview(0, 10));

		assertEquals("There is no Data", ex.getException_message());
	}

	@Test
	void getAllReview_whenData_returnsReviewPageResponse() {
		ReviewDetailsEntity entity = reviewWithReservation(1, 50);
		Page<ReviewDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(review_dao.getAllReview(any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = reviewService.getAllReview(0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		ReviewPageResponse body = (ReviewPageResponse) response.getBody();
		assertEquals(1, body.getContent().size());
		assertEquals(50, body.getContent().get(0).getReservationId());
	}

	@Test
	void getAllReview_whenPageBeyondLast_refetchesLastPage() {
		ReviewDetailsEntity row = reviewWithReservation(1, 1);
		when(review_dao.getAllReview(any(Pageable.class))).thenAnswer(invocation -> {
			Pageable p = invocation.getArgument(0);
			if (p.getPageNumber() == 2) {
				return new PageImpl<>(Collections.emptyList(), PageRequest.of(2, 10), 2);
			}
			return new PageImpl<>(List.of(row), PageRequest.of(0, 10), 2);
		});

		ResponseEntity<?> response = reviewService.getAllReview(2, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		verify(review_dao, times(2)).getAllReview(any(Pageable.class));
		assertEquals(0, ((ReviewPageResponse) response.getBody()).getCurrentPage());
	}

	@Test
	void getReviewByID_whenNegativeId_throwsInvalidIdException() {
		when(review_dao.getReviewByID(-1)).thenReturn(Optional.empty());

		InvalidIdException ex = assertThrows(InvalidIdException.class,
				() -> reviewService.getReviewByID(-1));

		assertEquals("ID Should be poitive integer....", ex.getException_message());
	}

	@Test
	void getReviewByID_whenNotFound_throwsIdNotFoundInDbException() {
		when(review_dao.getReviewByID(99)).thenReturn(Optional.empty());

		IdNotFoundInDbException ex = assertThrows(IdNotFoundInDbException.class,
				() -> reviewService.getReviewByID(99));

		assertEquals("Review Not Found...Please check by another Review ID...", ex.getException_message());
	}

	@Test
	void getReviewByID_whenFound_returnsFoundWithReservationId() {
		ReviewDetailsEntity entity = reviewWithReservation(3, 88);
		when(review_dao.getReviewByID(3)).thenReturn(Optional.of(entity));

		ResponseEntity<ReviewDetails> response = reviewService.getReviewByID(3);

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(88, response.getBody().getReservationId());
		assertEquals(5, response.getBody().getRating());
	}

	@Test
	void getReviewsByReservationId_whenNegativeId_throwsInvalidIdException() {
		assertThrows(InvalidIdException.class, () -> reviewService.getReviewsByReservationId(-1, 0, 10));
	}

	@Test
	void getReviewsByReservationId_whenEmpty_throwsIdNotFoundInDbException() {
		Page<ReviewDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(review_dao.getReviewsByReservationId(eq(5), any(Pageable.class))).thenReturn(empty);

		assertThrows(IdNotFoundInDbException.class, () -> reviewService.getReviewsByReservationId(5, 0, 10));
	}

	@Test
	void getReviewsByReservationId_whenData_returnsOk() {
		ReviewDetailsEntity entity = reviewWithReservation(1, 5);
		Page<ReviewDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(review_dao.getReviewsByReservationId(eq(5), any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = reviewService.getReviewsByReservationId(5, 0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals(5, ((ReviewPageResponse) response.getBody()).getContent().get(0).getReservationId());
	}

	@Test
	void getAverageRating_returnsDaoValue() {
		when(review_dao.getAverageRating()).thenReturn(4.25);

		ResponseEntity<Double> response = reviewService.getAverageRating();

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(4.25, response.getBody());
	}

	@Test
	void addReview_whenRatingInvalid_throwsInvalidRatingException() {
		ReviewDetails dto = new ReviewDetails(6, "x", LocalDate.now(), 1);

		assertThrows(InvalidRatingException.class, () -> reviewService.addReview(dto));
	}

	@Test
	void addReview_whenReservationIdNegative_throwsInvalidIdException() {
		ReviewDetails dto = new ReviewDetails(3, "x", LocalDate.now(), -1);

		assertThrows(InvalidIdException.class, () -> reviewService.addReview(dto));
	}

	@Test
	void addReview_whenReservationMissing_throwsInvalidReservationIdException() {
		ReviewDetails dto = new ReviewDetails(3, "x", LocalDate.now(), 10);
		when(reservation_dao.getReservationById(10)).thenReturn(Optional.empty());

		assertThrows(InvalidReservationIdException.class, () -> reviewService.addReview(dto));
	}

	@Test
	void addReview_whenValid_savesAndReturnsOk() {
		ReviewDetails dto = new ReviewDetails(4, "Nice", LocalDate.now(), 20);
		ReservationDetailsEntity res = new ReservationDetailsEntity();
		res.setReservationId(20);
		when(reservation_dao.getReservationById(20)).thenReturn(Optional.of(res));

		ResponseEntity<?> response = reviewService.addReview(dto);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals("Review added successfully", response.getBody());
		verify(review_dao).addReview(any(ReviewDetailsEntity.class));
	}

	@Test
	void updateRatingById_whenNegativeId_throwsInvalidIdException() {
		when(review_dao.updateRatingById(5, -1)).thenReturn(0L);

		InvalidIdException ex = assertThrows(InvalidIdException.class,
				() -> reviewService.updateRatingById(5, -1));

		assertEquals("id not found", ex.getException_message());
	}

	@Test
	void updateRatingById_whenNoRowUpdated_throwsIdNotFoundInDbException() {
		when(review_dao.updateRatingById(5, 10)).thenReturn(0L);

		assertThrows(IdNotFoundInDbException.class, () -> reviewService.updateRatingById(5, 10));
	}

	@Test
	void updateRatingById_whenUpdated_returnsOk() {
		when(review_dao.updateRatingById(4, 2)).thenReturn(1L);

		ResponseEntity<?> response = reviewService.updateRatingById(4, 2);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals(1L, response.getBody());
	}

	@Test
	void getReviewByUsingReviewDate_whenEmpty_throws() {
		Page<ReviewDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(review_dao.getReviewsByReviewDate(eq(LocalDate.of(2024, 3, 15)), any(Pageable.class)))
				.thenReturn(empty);

		assertThrows(IdNotFoundInDbException.class,
				() -> reviewService.getReviewByUsingReviewDate("2024-03-15", 0, 10));
	}

	@Test
	void getReviewByUsingReviewDate_whenData_returnsOk() {
		ReviewDetailsEntity entity = reviewWithReservation(1, 3);
		Page<ReviewDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(review_dao.getReviewsByReviewDate(eq(LocalDate.of(2024, 3, 15)), any(Pageable.class)))
				.thenReturn(page);

		ResponseEntity<?> response = reviewService.getReviewByUsingReviewDate("2024-03-15", 0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals(3, ((ReviewPageResponse) response.getBody()).getContent().get(0).getReservationId());
	}

	@Test
	void getReservationByReviewId_whenMissing_throws() {
		when(review_dao.getReservationByReviewId(9)).thenReturn(Optional.empty());

		assertThrows(IdNotFoundInDbException.class, () -> reviewService.getReservationByReviewId(9));
	}

	@Test
	void getReservationByReviewId_whenFound_returnsReservationDto() {
		ReviewDetailsEntity entity = reviewWithReservation(9, 100);
		when(review_dao.getReservationByReviewId(9)).thenReturn(Optional.of(entity));

		ResponseEntity<?> response = reviewService.getReservationByReviewId(9);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		ReservationDto dto = (ReservationDto) response.getBody();
		assertEquals(100, dto.getReservation_id());
		assertEquals("Jane", dto.getGuest_name());
		assertEquals(7, dto.getRoom_id());
	}

	@Test
	void getRoomNumberByReviewID_whenNegativeId_throwsInvalidIdException() {
		when(review_dao.getReviewByID(-2)).thenReturn(Optional.empty());

		assertThrows(InvalidIdException.class, () -> reviewService.getRoomNumberByReviewID(-2));
	}

	@Test
	void getRoomNumberByReviewID_whenNotFound_throws() {
		when(review_dao.getReviewByID(50)).thenReturn(Optional.empty());

		assertThrows(IdNotFoundInDbException.class, () -> reviewService.getRoomNumberByReviewID(50));
	}

	@Test
	void getRoomNumberByReviewID_whenFound_returnsRoomNumber() {
		ReviewDetailsEntity entity = reviewWithReservation(1, 1);
		when(review_dao.getReviewByID(1)).thenReturn(Optional.of(entity));

		ResponseEntity<Integer> response = reviewService.getRoomNumberByReviewID(1);

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(101, response.getBody());
	}

	@Test
	void getReviewsAboveGivenRating_whenRatingInvalid_throws() {
		assertThrows(InvalidRatingException.class, () -> reviewService.getReviewsAboveGivenRating(6, 0, 10));
	}

	@Test
	void getReviewsAboveGivenRating_whenEmpty_throwsNoReviewDataException() {
		Page<ReviewDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(review_dao.findReviewsAboveTheRating(eq(4), any(Pageable.class))).thenReturn(empty);

		assertThrows(NoReviewDataException.class, () -> reviewService.getReviewsAboveGivenRating(4, 0, 10));
	}

	@Test
	void getReviewsAboveGivenRating_whenData_returnsOk() {
		ReviewDetailsEntity entity = reviewWithReservation(1, 2);
		Page<ReviewDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(review_dao.findReviewsAboveTheRating(eq(3), any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = reviewService.getReviewsAboveGivenRating(3, 0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
	}

	@Test
	void getReviewCountByRating_whenEmpty_throwsResourceNotFoundException() {
		when(review_dao.findCountOfEachRating()).thenReturn(Collections.emptyList());

		ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
				() -> reviewService.getReviewCountByRating());

		assertEquals("No reviews found", ex.getExceptionmsg());
	}

	@Test
	void getReviewCountByRating_whenData_returnsOk() {
		when(review_dao.findCountOfEachRating()).thenReturn(List.of(new RatingCountDto(5, 10L)));

		ResponseEntity<?> response = reviewService.getReviewCountByRating();

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		@SuppressWarnings("unchecked")
		List<RatingCountDto> body = (List<RatingCountDto>) response.getBody();
		assertEquals(5, body.get(0).getRating());
		assertEquals(10L, body.get(0).getCount());
	}

	@Test
	void getReviewByRating_whenRatingInvalid_throws() {
		assertThrows(InvalidRatingException.class, () -> reviewService.getReviewByRating(6, 0, 10));
	}

	@Test
	void getReviewByRating_whenEmpty_throwsNoReviewDataException() {
		Page<ReviewDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(review_dao.getReviewByrating(eq(5), any(Pageable.class))).thenReturn(empty);

		assertThrows(NoReviewDataException.class, () -> reviewService.getReviewByRating(5, 0, 10));
	}

	@Test
	void getReviewByRating_whenData_returnsOk() {
		ReviewDetailsEntity entity = reviewWithReservation(1, 9);
		Page<ReviewDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(review_dao.getReviewByrating(eq(5), any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = reviewService.getReviewByRating(5, 0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
	}

	@Test
	void getReviewsByGuestName_whenBlank_throwsInvalidIdException() {
		assertThrows(InvalidIdException.class, () -> reviewService.getReviewsByGuestName("  ", 0, 10));
		assertThrows(InvalidIdException.class, () -> reviewService.getReviewsByGuestName(null, 0, 10));
	}

	@Test
	void getReviewsByGuestName_whenEmpty_throwsNoReviewDataException() {
		Page<ReviewDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(review_dao.getReviewsByGuestName(eq("Nobody"), any(Pageable.class))).thenReturn(empty);

		assertThrows(NoReviewDataException.class, () -> reviewService.getReviewsByGuestName("Nobody", 0, 10));
	}

	@Test
	void getReviewsByGuestName_whenData_returnsOk() {
		ReviewDetailsEntity entity = reviewWithReservation(1, 3);
		Page<ReviewDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(review_dao.getReviewsByGuestName(eq("Jane"), any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = reviewService.getReviewsByGuestName("Jane", 0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
	}

	@Test
	void getTopRatedRoomTypes_whenRatingInvalid_throws() {
		assertThrows(InvalidRatingException.class, () -> reviewService.getTopRatedRoomTypes(8));
	}

	@Test
	void getTopRatedRoomTypes_whenEmpty_throwsNoReviewDataException() {
		when(review_dao.getTopRatedRoomTypes(4.0)).thenReturn(Collections.emptyList());

		assertThrows(NoReviewDataException.class, () -> reviewService.getTopRatedRoomTypes(4));
	}

	@Test
	void getTopRatedRoomTypes_whenData_returnsDtos() {
		Object[] row = new Object[] { "Deluxe", 4.5d, 12L };
		List<Object[]> rows = new ArrayList<>();
		rows.add(row);
		when(review_dao.getTopRatedRoomTypes(3)).thenReturn(rows);

		ResponseEntity<?> response = reviewService.getTopRatedRoomTypes(3);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		@SuppressWarnings("unchecked")
		List<TopRatedRoomTypeDto> body = (List<TopRatedRoomTypeDto>) response.getBody();
		assertEquals(1, body.size());
		assertEquals("Deluxe", body.get(0).getTypeName());
		assertEquals(4.5d, body.get(0).getAverageRating());
		assertEquals(12L, body.get(0).getReviewCount());
	}

	@Test
	void getAllReview_clampsPageSizeMinimumToOne() {
		ReviewDetailsEntity entity = reviewWithReservation(1, 1);
		Page<ReviewDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 1), 1);
		when(review_dao.getAllReview(any(Pageable.class))).thenReturn(page);

		reviewService.getAllReview(0, 0);

		verify(review_dao).getAllReview(argThat(p -> p.getPageSize() == 1));
	}
}
