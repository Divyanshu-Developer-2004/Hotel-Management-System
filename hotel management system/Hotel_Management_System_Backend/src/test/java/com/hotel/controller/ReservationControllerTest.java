package com.hotel.controller;

import com.hotel.dto.ReservationDto;
import com.hotel.dto.UpdateDateDto;
import com.hotel.exceptions.reservation.InvalidPhoneNumberException;
import com.hotel.exceptions.reservation.InvalidReservationDateOrderException;
import com.hotel.exceptions.reservation.NoReservationsFoundException;
import com.hotel.exceptions.reservation.NoUpcomingReservationsFoundException;
import com.hotel.exceptions.reservation.ReservationNotFoundException;
import com.hotel.exceptions.reservation.RoomIdRequiredException;
import com.hotel.exceptions.reservation.RoomNotAvailableException;
import com.hotel.exceptions.reservation.RoomNotFoundException;
import com.hotel.services.ReservationService;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ReservationService reservationService;

	@Autowired
	private ObjectMapper objectMapper;

	private ReservationDto sampleReservation;

	@BeforeEach
	void setUp() {
		sampleReservation = new ReservationDto(1, "John Doe", "john.doe@example.com", "9876543210",
				LocalDate.of(2025, 6, 10), LocalDate.of(2025, 6, 15), 101);
	}

	// GET /api/reservations/getAllReservation

	@Nested
	@DisplayName("GET /api/reservations/getAllReservation")
	class GetAllReservations {

		@Test
		@DisplayName("should return 200 with page of reservations")
		void shouldReturn200() throws Exception {
			Page<ReservationDto> page = new PageImpl<>(Collections.singletonList(sampleReservation));
			doReturn(ResponseEntity.ok(page)).when(reservationService).reservationGet(any(Pageable.class));

			mockMvc.perform(get("/api/reservations/getAllReservation")).andExpect(status().isOk());
		}

		// NoReservationsFoundException → GlobalExceptionHandler → 404.

		@Test
		@DisplayName("should return 404 when no reservations exist (NoReservationsFoundException)")
		void whenNoReservations_shouldReturn404() throws Exception {
			when(reservationService.reservationGet(any(Pageable.class)))
					.thenThrow(new NoReservationsFoundException("No reservations found"));

			mockMvc.perform(get("/api/reservations/getAllReservation")).andExpect(status().isNotFound());
		}
	}

	// GET /api/reservations/getReservationById/{id}

	@Nested
	@DisplayName("GET /api/reservations/getReservationById/{id}")
	class GetReservationById {

		@Test
		@DisplayName("valid id should return 200 with reservation")
		void validId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok(sampleReservation)).when(reservationService).reservationById(1);

			mockMvc.perform(get("/api/reservations/getReservationById/1")).andExpect(status().isOk());

			verify(reservationService).reservationById(1);
		}

		// ReservationNotFoundException → 404.

		@Test
		@DisplayName("non-existent id should return 404 (ReservationNotFoundException)")
		void nonExistentId_shouldReturn404() throws Exception {
			when(reservationService.reservationById(999)).thenThrow(new ReservationNotFoundException(999));

			mockMvc.perform(get("/api/reservations/getReservationById/999")).andExpect(status().isNotFound());
		}

		// Non-integer path variable → Spring type conversion → 400
		@Test
		@DisplayName("non-numeric id should return 400 (type conversion)")
		void nonNumericId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/reservations/getReservationById/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(reservationService);
		}
	}

	// GET /api/reservations/getReservationByMail/{guest_email}

	@Nested
	@DisplayName("GET /api/reservations/getReservationByMail/{guest_email}")
	class GetReservationByGuestEmail {

		@Test
		@DisplayName("valid email should return 200 with page")
		void validEmail_shouldReturn200() throws Exception {
			Page<ReservationDto> page = new PageImpl<>(Collections.singletonList(sampleReservation));
			doReturn(ResponseEntity.ok(page)).when(reservationService).reservationByGuestMail(anyString(),
					any(Pageable.class));

			mockMvc.perform(get("/api/reservations/getReservationByMail/john.doe@example.com"))
					.andExpect(status().isOk());
		}

		// Email not found → NoReservationsFoundException → 404.

		@Test
		@DisplayName("unknown email should return 404 (NoReservationsFoundException)")
		void unknownEmail_shouldReturn404() throws Exception {
			when(reservationService.reservationByGuestMail(eq("nobody@example.com"), any(Pageable.class)))
					.thenThrow(new NoReservationsFoundException("No reservations for that email"));

			mockMvc.perform(get("/api/reservations/getReservationByMail/nobody@example.com"))
					.andExpect(status().isNotFound());
		}
	}

	// GET /api/reservations/getAllReservationForSpecificRoom/{room_id}

	@Nested
	@DisplayName("GET /api/reservations/getAllReservationForSpecificRoom/{room_id}")
	class GetAllReservationForSpecificRoom {

		@Test
		@DisplayName("valid room id should return 200")
		void validRoomId_shouldReturn200() throws Exception {
			Page<ReservationDto> page = new PageImpl<>(Collections.singletonList(sampleReservation));
			doReturn(ResponseEntity.ok(page)).when(reservationService).reservationByRoomId(anyInt(),
					any(Pageable.class));

			mockMvc.perform(get("/api/reservations/getAllReservationForSpecificRoom/101")).andExpect(status().isOk());
		}

		// Room with no reservations → NoReservationsFoundException → 404.

		@Test
		@DisplayName("room with no reservations should return 404")
		void roomWithNoReservations_shouldReturn404() throws Exception {
			when(reservationService.reservationByRoomId(eq(999), any(Pageable.class)))
					.thenThrow(new NoReservationsFoundException("No reservations for room 999"));

			mockMvc.perform(get("/api/reservations/getAllReservationForSpecificRoom/999"))
					.andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("non-numeric room id should return 400")
		void nonNumericRoomId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/reservations/getAllReservationForSpecificRoom/xyz"))
					.andExpect(status().isBadRequest());

			verifyNoInteractions(reservationService);
		}
	}

	// POST /api/reservations/addReservation

	@Nested
	@DisplayName("POST /api/reservations/addReservation")
	class AddReservation {

		@Test
		@DisplayName("valid body should return 200 when reservation created")
		void validBody_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("Reservation added successfully")).when(reservationService)
					.addReservation(any(ReservationDto.class));

			mockMvc.perform(post("/api/reservations/addReservation").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(sampleReservation))).andExpect(status().isOk());

			verify(reservationService).addReservation(any(ReservationDto.class));
		}

		// Room not available → RoomNotAvailableException → 409.

		@Test
		@DisplayName("unavailable room should return 409 (RoomNotAvailableException)")
		void roomUnavailable_shouldReturn409() throws Exception {
			when(reservationService.addReservation(any(ReservationDto.class)))
					.thenThrow(new RoomNotAvailableException(-1)); // can throw error

			mockMvc.perform(post("/api/reservations/addReservation").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(sampleReservation))).andExpect(status().isConflict());
		}

		// Room ID missing from request → RoomIdRequiredException → 400.

		@Test
		@DisplayName("missing room id should return 400 (RoomIdRequiredException)")
		void missingRoomId_shouldReturn400() throws Exception {
			when(reservationService.addReservation(any(ReservationDto.class))).thenThrow(new RoomIdRequiredException());

			// Create DTO with roomId = 0 (absent)
			ReservationDto badDto = new ReservationDto(0, "Jane", "jane@x.com", "1234567890", LocalDate.now(),
					LocalDate.now().plusDays(1), 0);

			mockMvc.perform(post("/api/reservations/addReservation").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(badDto))).andExpect(status().isBadRequest());
		}

		// Room ID in request not found → RoomNotFoundException → 404.

		@Test
		@DisplayName("non-existent room id should return 404 (RoomNotFoundException)")
		void roomNotFound_shouldReturn404() throws Exception {
			when(reservationService.addReservation(any(ReservationDto.class)))
					.thenThrow(new RoomNotFoundException(999));

			mockMvc.perform(post("/api/reservations/addReservation").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(sampleReservation))).andExpect(status().isNotFound());
		}

		// Invalid check-in/check-out date order → InvalidReservationDateOrderException
		// → 400.

		@Test
		@DisplayName("check-out before check-in should return 400 (InvalidReservationDateOrderException)")
		void invalidDateOrder_shouldReturn400() throws Exception {
			when(reservationService.addReservation(any(ReservationDto.class)))
					.thenThrow(new InvalidReservationDateOrderException());

			ReservationDto badDto = new ReservationDto(0, "Alice", "a@x.com", "1234567890", LocalDate.of(2025, 7, 10),
					LocalDate.of(2025, 7, 5), 1);

			mockMvc.perform(post("/api/reservations/addReservation").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(badDto))).andExpect(status().isBadRequest());
		}

		// Missing request body → Spring returns 400.

		@Test
		@DisplayName("missing body should return 400")
		void missingBody_shouldReturn400() throws Exception {
			mockMvc.perform(post("/api/reservations/addReservation").contentType(MediaType.APPLICATION_JSON))
					.andExpect(status().isBadRequest());

			verifyNoInteractions(reservationService);
		}

		@Test
		@DisplayName("wrong content-type should return 415")
		void wrongContentType_shouldReturn415() throws Exception {
			mockMvc.perform(
					post("/api/reservations/addReservation").contentType(MediaType.TEXT_PLAIN).content("bad data"))
					.andExpect(status().isUnsupportedMediaType());

			verifyNoInteractions(reservationService);
		}
	}

	// PATCH /api/reservations/updatePhone/{id}/{phone}

	@Nested
	@DisplayName("PATCH /api/reservations/updatePhone/{id}/{phone}")
	class UpdatePhone {

		@Test
		@DisplayName("valid id and phone should return 200")
		void validUpdate_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("Phone updated")).when(reservationService).updatePhone(1, "1234567890");

			mockMvc.perform(patch("/api/reservations/updatePhone/1/1234567890")).andExpect(status().isOk());

			verify(reservationService).updatePhone(1, "1234567890");
		}

		// ReservationNotFoundException when id doesn't exist → 404.

		@Test
		@DisplayName("non-existent reservation id should return 404")
		void nonExistentId_shouldReturn404() throws Exception {
			when(reservationService.updatePhone(eq(999), anyString())).thenThrow(new ReservationNotFoundException(999));

			mockMvc.perform(patch("/api/reservations/updatePhone/999/1234567890")).andExpect(status().isNotFound());
		}

		// Invalid phone format → InvalidPhoneNumberException → 400.

		@Test
		@DisplayName("invalid phone format should return 400 (InvalidPhoneNumberException)")
		void invalidPhone_shouldReturn400() throws Exception {
			when(reservationService.updatePhone(eq(1), anyString())).thenThrow(new InvalidPhoneNumberException());

			mockMvc.perform(patch("/api/reservations/updatePhone/1/notaphone")).andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("non-numeric reservation id should return 400")
		void nonNumericId_shouldReturn400() throws Exception {
			mockMvc.perform(patch("/api/reservations/updatePhone/abc/1234567890")).andExpect(status().isBadRequest());

			verifyNoInteractions(reservationService);
		}
	}

	// GET /api/reservations/getReservationsByDateRange

	@Nested
	@DisplayName("GET /api/reservations/getReservationsByDateRange")
	class GetReservationsByDateRange {

		@Test
		@DisplayName("valid date range should return 200")
		void validRange_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("reservations in range")).when(reservationService)
					.getReservationsInSpecificDateRange(any(LocalDate.class), any(LocalDate.class),
							any(Pageable.class));

			mockMvc.perform(get("/api/reservations/getReservationsByDateRange").param("startDate", "2025-06-01")
					.param("endDate", "2025-06-30")).andExpect(status().isOk());
		}

		// Start > End → InvalidReservationDateOrderException → 400.

		@Test
		@DisplayName("inverted date range should return 400")
		void invertedRange_shouldReturn400() throws Exception {
			when(reservationService.getReservationsInSpecificDateRange(any(LocalDate.class), any(LocalDate.class),
					any(Pageable.class))).thenThrow(new InvalidReservationDateOrderException());

			mockMvc.perform(get("/api/reservations/getReservationsByDateRange").param("startDate", "2025-12-31")
					.param("endDate", "2025-01-01")).andExpect(status().isBadRequest());
		}

		// Missing required params → Spring returns 400 before service.

		@Test
		@DisplayName("missing date params should return 400")
		void missingParams_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/reservations/getReservationsByDateRange")).andExpect(status().isBadRequest());

			verifyNoInteractions(reservationService);
		}

		// No reservations in range → 404.

		@Test
		@DisplayName("range with no reservations should return 404")
		void rangeWithNoReservations_shouldReturn404() throws Exception {
			when(reservationService.getReservationsInSpecificDateRange(any(LocalDate.class), any(LocalDate.class),
					any(Pageable.class))).thenThrow(new NoReservationsFoundException("No reservations in that range"));

			mockMvc.perform(get("/api/reservations/getReservationsByDateRange").param("startDate", "2030-01-01")
					.param("endDate", "2030-01-31")).andExpect(status().isNotFound());
		}
	}

	// GET /api/reservations/getReservationsByCheckInDate

	@Nested
	@DisplayName("GET /api/reservations/getReservationsByCheckInDate")
	class GetReservationsByCheckInDate {

		@Test
		@DisplayName("valid check-in date should return 200")
		void validDate_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok(Page.empty())).when(reservationService)
					.getReservationsUsingCheckInDate(any(LocalDate.class), any(Pageable.class));

			mockMvc.perform(get("/api/reservations/getReservationsByCheckInDate").param("CheckInDate", "2025-06-10"))
					.andExpect(status().isOk());
		}

		// Missing required 'CheckInDate' param → Spring returns 400.

		@Test
		@DisplayName("missing CheckInDate param should return 400")
		void missingParam_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/reservations/getReservationsByCheckInDate")).andExpect(status().isBadRequest());

			verifyNoInteractions(reservationService);
		}

		@Test
		@DisplayName("no reservations for date should return 404")
		void noReservationsForDate_shouldReturn404() throws Exception {
			when(reservationService.getReservationsUsingCheckInDate(any(LocalDate.class), any(Pageable.class)))
					.thenThrow(new NoReservationsFoundException("No check-ins on that date"));

			mockMvc.perform(get("/api/reservations/getReservationsByCheckInDate").param("CheckInDate", "2030-01-01"))
					.andExpect(status().isNotFound());
		}
	}

	// GET /api/reservations/getReservationByGuestName/{guestName}

	@Nested
	@DisplayName("GET /api/reservations/getReservationByGuestName/{guestName}")
	class GetReservationByGuestName {

		@Test
		@DisplayName("valid guest name should return 200")
		void validName_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok(Page.empty())).when(reservationService).getReservationByGuestName(anyString(),
					any(Pageable.class));

			mockMvc.perform(get("/api/reservations/getReservationByGuestName/John")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("unknown guest name should return 404")
		void unknownName_shouldReturn404() throws Exception {
			when(reservationService.getReservationByGuestName(eq("Ghost"), any(Pageable.class)))
					.thenThrow(new NoReservationsFoundException("No reservations for Ghost"));

			mockMvc.perform(get("/api/reservations/getReservationByGuestName/Ghost")).andExpect(status().isNotFound());
		}
	}

	// GET /api/reservations/getUpcomingReservations

	@Nested
	@DisplayName("GET /api/reservations/getUpcomingReservations")
	class GetFutureReservations {

		@Test
		@DisplayName("should return 200 with upcoming reservations")
		void shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok(Page.empty())).when(reservationService)
					.getUpcomingReservations(any(Pageable.class));

			mockMvc.perform(get("/api/reservations/getUpcomingReservations")).andExpect(status().isOk());
		}

		// NoUpcomingReservationsFoundException → 404.

		@Test
		@DisplayName("no upcoming reservations should return 404")
		void noUpcoming_shouldReturn404() throws Exception {
			when(reservationService.getUpcomingReservations(any(Pageable.class)))
					.thenThrow(new NoUpcomingReservationsFoundException("No upcoming reservations"));

			mockMvc.perform(get("/api/reservations/getUpcomingReservations")).andExpect(status().isNotFound());
		}
	}

	// PATCH /api/reservations/updateCheckInAndCheckOutDate/{id}

	@Nested
	@DisplayName("PATCH /api/reservations/updateCheckInAndCheckOutDate/{id}")
	class UpdateCheckInAndCheckOutDate {

		@Test
		@DisplayName("valid id and body should return 200")
		void validUpdate_shouldReturn200() throws Exception {
			UpdateDateDto dto = new UpdateDateDto(LocalDate.of(2025, 7, 1), LocalDate.of(2025, 7, 7));
			doReturn(ResponseEntity.ok("Dates updated")).when(reservationService).updateCheckInAndCheckOutDate(eq(1),
					any(UpdateDateDto.class));

			mockMvc.perform(patch("/api/reservations/updateCheckInAndCheckOutDate/1")
					.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(dto)))
					.andExpect(status().isOk());
		}

		// Reservation not found → ReservationNotFoundException → 404.

		@Test
		@DisplayName("non-existent reservation should return 404")
		void nonExistentReservation_shouldReturn404() throws Exception {
			UpdateDateDto dto = new UpdateDateDto(LocalDate.of(2025, 7, 1), LocalDate.of(2025, 7, 7));
			when(reservationService.updateCheckInAndCheckOutDate(eq(999), any(UpdateDateDto.class)))
					.thenThrow(new ReservationNotFoundException(999));

			mockMvc.perform(patch("/api/reservations/updateCheckInAndCheckOutDate/999")
					.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(dto)))
					.andExpect(status().isNotFound());
		}

		// Check-out before check-in → InvalidReservationDateOrderException → 400.

		@Test
		@DisplayName("check-out before check-in should return 400")
		void invalidDateOrder_shouldReturn400() throws Exception {
			UpdateDateDto dto = new UpdateDateDto(LocalDate.of(2025, 7, 10), LocalDate.of(2025, 7, 5));
			when(reservationService.updateCheckInAndCheckOutDate(eq(1), any(UpdateDateDto.class)))
					.thenThrow(new InvalidReservationDateOrderException());

			mockMvc.perform(patch("/api/reservations/updateCheckInAndCheckOutDate/1")
					.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(dto)))
					.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("missing body should return 400")
		void missingBody_shouldReturn400() throws Exception {
			mockMvc.perform(
					patch("/api/reservations/updateCheckInAndCheckOutDate/1").contentType(MediaType.APPLICATION_JSON))
					.andExpect(status().isBadRequest());

			verifyNoInteractions(reservationService);
		}
	}

	// GET /api/reservations/getCurrentlyCheckedInGuests

	@Nested
	@DisplayName("GET /api/reservations/getCurrentlyCheckedInGuests")
	class GetCurrentlyCheckedInGuests {

		@Test
		@DisplayName("should return 200 with checked-in guests")
		void shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("currently checked-in guests")).when(reservationService)
					.getCurrentlyCheckedInGuests(any(Pageable.class));

			mockMvc.perform(get("/api/reservations/getCurrentlyCheckedInGuests")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("no guests checked in should return 404")
		void noGuestsCheckedIn_shouldReturn404() throws Exception {
			when(reservationService.getCurrentlyCheckedInGuests(any(Pageable.class)))
					.thenThrow(new NoReservationsFoundException("No guests currently checked in"));

			mockMvc.perform(get("/api/reservations/getCurrentlyCheckedInGuests")).andExpect(status().isNotFound());
		}
	}

	// GET /api/reservations/getReservationsExpiringToday

	@Nested
	@DisplayName("GET /api/reservations/getReservationsExpiringToday")
	class GetReservationsExpiringToday {

		@Test
		@DisplayName("should return 200 with expiring reservations")
		void shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("reservations expiring today")).when(reservationService)
					.getReservationsExpiringToday(any(Pageable.class));

			mockMvc.perform(get("/api/reservations/getReservationsExpiringToday")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("no expiring reservations should return 404")
		void noneExpiring_shouldReturn404() throws Exception {
			when(reservationService.getReservationsExpiringToday(any(Pageable.class)))
					.thenThrow(new NoReservationsFoundException("No reservations expire today"));

			mockMvc.perform(get("/api/reservations/getReservationsExpiringToday")).andExpect(status().isNotFound());
		}
	}

	// GET /api/reservations/getRoomTypeDetailsByReservationId/{reservationid}

	@Nested
	@DisplayName("GET /api/reservations/getRoomTypeDetailsByReservationId/{reservationid}")
	class GetRoomTypeByReservation {

		@Test
		@DisplayName("valid reservation id should return 200 with room type")
		void validId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("room type for reservation 1")).when(reservationService)
					.getRoomTypeByReservationId(1);

			mockMvc.perform(get("/api/reservations/getRoomTypeDetailsByReservationId/1")).andExpect(status().isOk());

			verify(reservationService).getRoomTypeByReservationId(1);
		}

		@Test
		@DisplayName("non-existent reservation id should return 404")
		void nonExistentId_shouldReturn404() throws Exception {
			when(reservationService.getRoomTypeByReservationId(999)).thenThrow(new ReservationNotFoundException(999));

			mockMvc.perform(get("/api/reservations/getRoomTypeDetailsByReservationId/999"))
					.andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("non-numeric reservation id should return 400")
		void nonNumericId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/reservations/getRoomTypeDetailsByReservationId/abc"))
					.andExpect(status().isBadRequest());

			verifyNoInteractions(reservationService);
		}
	}
}
