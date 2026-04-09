package com.hotel.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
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
import com.hotel.dao.RoomDao;
import com.hotel.dto.ReservationDto;
import com.hotel.dto.ReservationGuestInfoDto;
import com.hotel.dto.ReservationResponseDTO;
import com.hotel.dto.RoomTypeDetails;
import com.hotel.dto.UpdateDateDto;
import com.hotel.entity.ReservationDetailsEntity;
import com.hotel.entity.RoomDetailsEntity;
import com.hotel.entity.RoomTypeDetailsEntity;
import com.hotel.exceptions.ResourceNotFoundException;
import com.hotel.exceptions.payment.EmptyDbNoDataException;
import com.hotel.exceptions.reservation.InvalidPhoneNumberException;
import com.hotel.exceptions.reservation.InvalidReservationDateOrderException;
import com.hotel.exceptions.reservation.NoReservationsFoundException;
import com.hotel.exceptions.reservation.NoUpcomingReservationsFoundException;
import com.hotel.exceptions.reservation.ReservationNotFoundException;
import com.hotel.exceptions.reservation.RoomIdRequiredException;
import com.hotel.exceptions.reservation.RoomNotAvailableException;
import com.hotel.exceptions.reservation.RoomNotFoundException;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

	@Mock
	private ReservationDao reservationDao;

	@Mock
	private RoomDao roomDao;

	@Spy
	private ModelMapper modelMapper = new ModelMapper();

	@InjectMocks
	private ReservationService reservationService;

	private static RoomTypeDetailsEntity sampleRoomType() {
		return new RoomTypeDetailsEntity(1, "Deluxe", "Nice", 2, new BigDecimal("150.00"));
	}

	private static RoomDetailsEntity sampleRoom(int roomId, boolean available) {
		return new RoomDetailsEntity(roomId, 100 + roomId, available, sampleRoomType());
	}

	private static ReservationDetailsEntity sampleReservation(int resId, RoomDetailsEntity room) {
		return new ReservationDetailsEntity(resId, "Alice", "alice@example.com", "9876543210",
				LocalDate.of(2025, 6, 1), LocalDate.of(2025, 6, 5), room);
	}

	@Test
	void reservationGet_returnsPage() {
		RoomDetailsEntity room = sampleRoom(3, true);
		ReservationDetailsEntity res = sampleReservation(1, room);
		Page<ReservationDetailsEntity> page = new PageImpl<>(List.of(res), PageRequest.of(0, 10), 1);
		when(reservationDao.getAllReservations(any(Pageable.class))).thenReturn(page);

		ResponseEntity<Page<ReservationDto>> response = reservationService.reservationGet(PageRequest.of(0, 10));

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(1, response.getBody().getTotalElements());
		assertEquals("Alice", response.getBody().getContent().get(0).getGuest_name());
	}
	
	@Test
	void reservationGet_whenRequestedPageOutOfBounds_returnsLastPage() {
		RoomDetailsEntity room = sampleRoom(3, true);
		ReservationDetailsEntity res = sampleReservation(1, room);
		Pageable requested = PageRequest.of(4, 2);
		Page<ReservationDetailsEntity> outOfBounds = new PageImpl<>(Collections.emptyList(), requested, 3);
		Page<ReservationDetailsEntity> lastPage = new PageImpl<>(List.of(res), PageRequest.of(1, 2), 3);
		when(reservationDao.getAllReservations(any(Pageable.class))).thenReturn(outOfBounds, lastPage);
		
		ResponseEntity<Page<ReservationDto>> response = reservationService.reservationGet(requested);
		
		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(1, response.getBody().getNumber());
		assertEquals("Alice", response.getBody().getContent().get(0).getGuest_name());
		verify(reservationDao, times(2)).getAllReservations(any(Pageable.class));
	}

	@Test
	void reservationById_whenFound_returnsFound() {
		RoomDetailsEntity room = sampleRoom(3, true);
		ReservationDetailsEntity res = sampleReservation(10, room);
		when(reservationDao.getReservationById(10)).thenReturn(Optional.of(res));

		ResponseEntity<?> response = reservationService.reservationById(10);

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(10, ((ReservationDto) response.getBody()).getReservation_id());
	}

	@Test
	void reservationById_whenMissing_throwsReservationNotFoundException() {
		when(reservationDao.getReservationById(404)).thenReturn(Optional.empty());

		ReservationNotFoundException ex = assertThrows(ReservationNotFoundException.class,
				() -> reservationService.reservationById(404));

		assertEquals(404, ex.getReservationId());
	}

	@Test
	void reservationByGuestMail_whenEmpty_throws() {
		Page<ReservationDetailsEntity> empty = new PageImpl<>(Collections.emptyList());
		when(reservationDao.getByGuestEmail(eq("x@y.com"), any(Pageable.class))).thenReturn(empty);

		assertThrows(NoReservationsFoundException.class,
				() -> reservationService.reservationByGuestMail("x@y.com", PageRequest.of(0, 10)));
	}

	@Test
	void reservationByGuestMail_whenData_returnsFound() {
		RoomDetailsEntity room = sampleRoom(1, true);
		ReservationDetailsEntity res = sampleReservation(1, room);
		Page<ReservationDetailsEntity> page = new PageImpl<>(List.of(res));
		when(reservationDao.getByGuestEmail(eq("a@b.com"), any(Pageable.class))).thenReturn(page);

		ResponseEntity<Page<ReservationDto>> response = reservationService
				.reservationByGuestMail("a@b.com", PageRequest.of(0, 10));

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
	}

	@Test
	void reservationByRoomId_whenRoomMissing_throwsRoomNotFoundException() {
		when(roomDao.getRoomDetailsById(9)).thenReturn(null);

		RoomNotFoundException ex = assertThrows(RoomNotFoundException.class,
				() -> reservationService.reservationByRoomId(9, PageRequest.of(0, 10)));

		assertEquals(9, ex.getRoomId());
	}

	@Test
	void reservationByRoomId_whenNoReservations_throwsNoReservationsFoundException() {
		when(roomDao.getRoomDetailsById(3)).thenReturn(sampleRoom(3, true));
		Page<ReservationDetailsEntity> empty = new PageImpl<>(Collections.emptyList());
		when(reservationDao.getByRoomId(3, PageRequest.of(0, 10))).thenReturn(empty);

		assertThrows(NoReservationsFoundException.class,
				() -> reservationService.reservationByRoomId(3, PageRequest.of(0, 10)));
	}

	@Test
	void reservationByRoomId_whenData_returnsFound() {
		when(roomDao.getRoomDetailsById(3)).thenReturn(sampleRoom(3, true));
		ReservationDetailsEntity res = sampleReservation(1, sampleRoom(3, true));
		Page<ReservationDetailsEntity> page = new PageImpl<>(List.of(res));
		when(reservationDao.getByRoomId(3, PageRequest.of(0, 10))).thenReturn(page);

		ResponseEntity<Page<ReservationDto>> response = reservationService
				.reservationByRoomId(3, PageRequest.of(0, 10));

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
	}

	@Test
	void addReservation_whenPhoneInvalid_throws() {
		ReservationDto dto = new ReservationDto();
		dto.setGuest_phone("123");
		dto.setRoom_id(1);

		assertThrows(InvalidPhoneNumberException.class, () -> reservationService.addReservation(dto));
	}

	@Test
	void addReservation_whenRoomIdMissing_throws() {
		ReservationDto dto = new ReservationDto();
		dto.setGuest_phone("1234567890");
		dto.setRoom_id(null);

		assertThrows(RoomIdRequiredException.class, () -> reservationService.addReservation(dto));
	}

	@Test
	void addReservation_whenCheckoutBeforeCheckin_throws() {
		ReservationDto dto = new ReservationDto();
		dto.setGuest_phone("1234567890");
		dto.setRoom_id(1);
		dto.setCheck_in_date(LocalDate.of(2025, 6, 10));
		dto.setCheck_out_date(LocalDate.of(2025, 6, 1));

		assertThrows(InvalidReservationDateOrderException.class,
				() -> reservationService.addReservation(dto));
	}

	@Test
	void addReservation_whenRoomNotFound_throws() {
		ReservationDto dto = new ReservationDto();
		dto.setGuest_phone("1234567890");
		dto.setRoom_id(99);
		dto.setCheck_in_date(LocalDate.of(2025, 6, 1));
		dto.setCheck_out_date(LocalDate.of(2025, 6, 5));
		when(roomDao.getRoomDetailsById(99)).thenReturn(null);

		assertThrows(RoomNotFoundException.class, () -> reservationService.addReservation(dto));
	}

	@Test
	void addReservation_whenRoomUnavailableAndCheckoutDatesExist_throwsRoomNotAvailableException() {
		RoomDetailsEntity room = sampleRoom(2, false);
		when(roomDao.getRoomDetailsById(2)).thenReturn(room);
		when(reservationDao.getCheckOutDate(LocalDate.of(2025, 7, 1), 2))
				.thenReturn(List.of(LocalDate.of(2025, 7, 3)));

		ReservationDto dto = new ReservationDto();
		dto.setGuest_phone("1234567890");
		dto.setRoom_id(2);
		dto.setCheck_in_date(LocalDate.of(2025, 7, 1));
		dto.setCheck_out_date(LocalDate.of(2025, 7, 5));

		RoomNotAvailableException ex = assertThrows(RoomNotAvailableException.class,
				() -> reservationService.addReservation(dto));

		assertEquals(2, ex.getRoomId());
	}

	@Test
	void addReservation_whenValid_savesAndReturnsOk() {
		RoomDetailsEntity room = sampleRoom(4, true);
		when(roomDao.getRoomDetailsById(4)).thenReturn(room);
		ReservationDetailsEntity saved = sampleReservation(100, room);
		when(reservationDao.saveReservation(any(ReservationDetailsEntity.class))).thenReturn(saved);

		ReservationDto dto = new ReservationDto();
		dto.setGuest_phone("1234567890");
		dto.setRoom_id(4);
		dto.setGuest_name("Bob");
		dto.setGuest_email("bob@example.com");
		dto.setCheck_in_date(LocalDate.of(2025, 8, 1));
		dto.setCheck_out_date(LocalDate.of(2025, 8, 4));

		ResponseEntity<?> response = reservationService.addReservation(dto);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals(100, ((ReservationDto) response.getBody()).getReservation_id());
	}

	@Test
	void updatePhone_whenInvalid_throws() {
		assertThrows(InvalidPhoneNumberException.class, () -> reservationService.updatePhone(1, "abc"));
	}

	@Test
	void updatePhone_whenNoRows_throwsReservationNotFoundException() {
		when(reservationDao.updatePhoneById(2, "1111111111")).thenReturn(0);

		assertThrows(ReservationNotFoundException.class,
				() -> reservationService.updatePhone(2, "1111111111"));
	}

	@Test
	void updatePhone_whenUpdated_returnsAccepted() {
		when(reservationDao.updatePhoneById(2, "2222222222")).thenReturn(1);

		ResponseEntity<String> response = reservationService.updatePhone(2, "2222222222");

		assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
		assertEquals("SUCCESS: Phone updated for reservation ID 2", response.getBody());
	}

	@Test
	void getReservationsInSpecificDateRange_whenStartAfterEnd_returnsBadRequest() {
		ResponseEntity<?> response = reservationService.getReservationsInSpecificDateRange(
				LocalDate.of(2025, 6, 10), LocalDate.of(2025, 6, 1), PageRequest.of(0, 10));

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("Start date must be before end date", response.getBody());
	}

	@Test
	void getReservationsInSpecificDateRange_whenEmpty_returnsNotFound() {
		Page<ReservationDetailsEntity> empty = new PageImpl<>(Collections.emptyList());
		when(reservationDao.getReservationsInDateRange(any(LocalDate.class), any(LocalDate.class),
				any(Pageable.class))).thenReturn(empty);

		ResponseEntity<?> response = reservationService.getReservationsInSpecificDateRange(
				LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31), PageRequest.of(0, 10));

		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
	}

	@Test
	void getReservationsInSpecificDateRange_whenData_returnsOk() {
		RoomDetailsEntity room = sampleRoom(1, true);
		ReservationDetailsEntity res = sampleReservation(1, room);
		Page<ReservationDetailsEntity> page = new PageImpl<>(List.of(res));
		when(reservationDao.getReservationsInDateRange(any(LocalDate.class), any(LocalDate.class),
				any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = reservationService.getReservationsInSpecificDateRange(
				LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31), PageRequest.of(0, 10));

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		@SuppressWarnings("unchecked")
		Page<ReservationResponseDTO> body = (Page<ReservationResponseDTO>) response.getBody();
		assertEquals("Alice", body.getContent().get(0).getGuest_name());
		assertEquals("Deluxe", body.getContent().get(0).getType_name());
	}

	@Test
	void getReservationsUsingCheckInDate_whenEmpty_throws() {
		Page<ReservationDetailsEntity> empty = new PageImpl<>(Collections.emptyList());
		when(reservationDao.findReservationsUsingCheckInDate(eq(LocalDate.of(2025, 3, 1)), any(Pageable.class)))
				.thenReturn(empty);

		assertThrows(NoReservationsFoundException.class,
				() -> reservationService.getReservationsUsingCheckInDate(LocalDate.of(2025, 3, 1),
						PageRequest.of(0, 10)));
	}

	@Test
	void getReservationsUsingCheckInDate_whenData_returnsOk() {
		RoomDetailsEntity room = sampleRoom(1, true);
		ReservationDetailsEntity res = sampleReservation(1, room);
		Page<ReservationDetailsEntity> page = new PageImpl<>(List.of(res));
		when(reservationDao.findReservationsUsingCheckInDate(eq(LocalDate.of(2025, 3, 1)), any(Pageable.class)))
				.thenReturn(page);

		ResponseEntity<Page<ReservationResponseDTO>> response = reservationService
				.getReservationsUsingCheckInDate(LocalDate.of(2025, 3, 1), PageRequest.of(0, 10));

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals(101, response.getBody().getContent().get(0).getRoom_number());
	}

	@Test
	void getReservationByGuestName_whenEmpty_throws() {
		Page<ReservationDetailsEntity> empty = new PageImpl<>(Collections.emptyList());
		when(reservationDao.findReservationsByGuestName(eq("Nobody"), any(Pageable.class))).thenReturn(empty);

		assertThrows(NoReservationsFoundException.class,
				() -> reservationService.getReservationByGuestName("Nobody", PageRequest.of(0, 10)));
	}

	@Test
	void getReservationByGuestName_whenData_returnsFound() {
		RoomDetailsEntity room = sampleRoom(1, true);
		ReservationDetailsEntity res = sampleReservation(1, room);
		Page<ReservationDetailsEntity> page = new PageImpl<>(List.of(res));
		when(reservationDao.findReservationsByGuestName(eq("Alice"), any(Pageable.class))).thenReturn(page);

		ResponseEntity<Page<ReservationGuestInfoDto>> response = reservationService
				.getReservationByGuestName("Alice", PageRequest.of(0, 10));

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals("alice@example.com", response.getBody().getContent().get(0).getGuest_email());
	}

	@Test
	void getUpcomingReservations_whenEmpty_throws() {
		Page<ReservationDetailsEntity> empty = new PageImpl<>(Collections.emptyList());
		when(reservationDao.findTheUpcomingReservations(any(Pageable.class))).thenReturn(empty);

		NoUpcomingReservationsFoundException ex = assertThrows(NoUpcomingReservationsFoundException.class,
				() -> reservationService.getUpcomingReservations(PageRequest.of(0, 10)));

		assertEquals("No Upcoming Reservations Found", ex.getExceptionmsg());
	}

	@Test
	void getUpcomingReservations_whenData_returnsFound() {
		RoomDetailsEntity room = sampleRoom(1, true);
		ReservationDetailsEntity res = sampleReservation(1, room);
		Page<ReservationDetailsEntity> page = new PageImpl<>(List.of(res));
		when(reservationDao.findTheUpcomingReservations(any(Pageable.class))).thenReturn(page);

		ResponseEntity<Page<ReservationGuestInfoDto>> response = reservationService
				.getUpcomingReservations(PageRequest.of(0, 10));

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
	}

	@Test
	void updateCheckInAndCheckOutDate_whenBothDatesNull_throwsIllegalArgumentException() {
		UpdateDateDto dto = new UpdateDateDto(null, null);
		assertThrows(IllegalArgumentException.class,
				() -> reservationService.updateCheckInAndCheckOutDate(1, dto));
	}

	@Test
	void updateCheckInAndCheckOutDate_whenReservationMissing_throwsResourceNotFoundException() {
		when(reservationDao.getReservationById(5)).thenReturn(Optional.empty());
		UpdateDateDto dto = new UpdateDateDto(LocalDate.of(2025, 1, 2), null);

		assertThrows(ResourceNotFoundException.class,
				() -> reservationService.updateCheckInAndCheckOutDate(5, dto));
	}

	@Test
	void updateCheckInAndCheckOutDate_whenCheckInUnchanged_throws() {
		LocalDate d = LocalDate.of(2025, 6, 1);
		RoomDetailsEntity room = sampleRoom(1, true);
		ReservationDetailsEntity existing = sampleReservation(1, room);
		when(reservationDao.getReservationById(1)).thenReturn(Optional.of(existing));

		UpdateDateDto dto = new UpdateDateDto(d, null);

		assertThrows(IllegalArgumentException.class,
				() -> reservationService.updateCheckInAndCheckOutDate(1, dto));
	}

	@Test
	void updateCheckInAndCheckOutDate_whenFinalOrderInvalid_throws() {
		RoomDetailsEntity room = sampleRoom(1, true);
		ReservationDetailsEntity existing = new ReservationDetailsEntity(1, "A", "a@a.com", "1234567890",
				LocalDate.of(2025, 6, 1), LocalDate.of(2025, 6, 10), room);
		when(reservationDao.getReservationById(1)).thenReturn(Optional.of(existing));

		UpdateDateDto dto = new UpdateDateDto(LocalDate.of(2025, 6, 15), LocalDate.of(2025, 6, 5));

		assertThrows(IllegalArgumentException.class,
				() -> reservationService.updateCheckInAndCheckOutDate(1, dto));
	}

	@Test
	void updateCheckInAndCheckOutDate_whenBothProvided_callsUpdateBothDates() {
		RoomDetailsEntity room = sampleRoom(1, true);
		ReservationDetailsEntity existing = new ReservationDetailsEntity(1, "A", "a@a.com", "1234567890",
				LocalDate.of(2025, 6, 1), LocalDate.of(2025, 6, 10), room);
		when(reservationDao.getReservationById(1)).thenReturn(Optional.of(existing));

		UpdateDateDto dto = new UpdateDateDto(LocalDate.of(2025, 7, 1), LocalDate.of(2025, 7, 8));

		ResponseEntity<?> response = reservationService.updateCheckInAndCheckOutDate(1, dto);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		verify(reservationDao).updateBothDates(eq(1), eq(LocalDate.of(2025, 7, 1)), eq(LocalDate.of(2025, 7, 8)));
	}

	@Test
	void updateCheckInAndCheckOutDate_whenOnlyCheckOutProvided_callsUpdateCheckOutDate() {
		RoomDetailsEntity room = sampleRoom(1, true);
		ReservationDetailsEntity existing = new ReservationDetailsEntity(1, "A", "a@a.com", "1234567890",
				LocalDate.of(2025, 6, 1), LocalDate.of(2025, 6, 10), room);
		when(reservationDao.getReservationById(1)).thenReturn(Optional.of(existing));

		UpdateDateDto dto = new UpdateDateDto(null, LocalDate.of(2025, 6, 20));

		ResponseEntity<?> response = reservationService.updateCheckInAndCheckOutDate(1, dto);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		verify(reservationDao).updateCheckOutDate(eq(1), eq(LocalDate.of(2025, 6, 20)));
	}

	@Test
	void getCurrentlyCheckedInGuests_whenEmpty_throws() {
		Page<ReservationDetailsEntity> empty = new PageImpl<>(Collections.emptyList());
		when(reservationDao.getCurrentlyCheckedInGuests(any(Pageable.class))).thenReturn(empty);

		assertThrows(EmptyDbNoDataException.class,
				() -> reservationService.getCurrentlyCheckedInGuests(PageRequest.of(0, 10)));
	}

	@Test
	void getCurrentlyCheckedInGuests_whenData_returnsOk() {
		RoomDetailsEntity room = sampleRoom(1, true);
		ReservationDetailsEntity res = sampleReservation(1, room);
		Page<ReservationDetailsEntity> page = new PageImpl<>(List.of(res));
		when(reservationDao.getCurrentlyCheckedInGuests(any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = reservationService.getCurrentlyCheckedInGuests(PageRequest.of(0, 10));

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
	}

	@Test
	void getReservationsExpiringToday_whenEmpty_throws() {
		Page<ReservationDetailsEntity> empty = new PageImpl<>(Collections.emptyList());
		when(reservationDao.getReservationsExpiringToday(any(Pageable.class))).thenReturn(empty);

		assertThrows(EmptyDbNoDataException.class,
				() -> reservationService.getReservationsExpiringToday(PageRequest.of(0, 10)));
	}

	@Test
	void getReservationsExpiringToday_whenData_returnsOk() {
		RoomDetailsEntity room = sampleRoom(1, true);
		ReservationDetailsEntity res = sampleReservation(1, room);
		Page<ReservationDetailsEntity> page = new PageImpl<>(List.of(res));
		when(reservationDao.getReservationsExpiringToday(any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = reservationService.getReservationsExpiringToday(PageRequest.of(0, 10));

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
	}

	@Test
	void getRoomTypeByReservationId_whenNegative_throwsReservationNotFoundException() {
		assertThrows(ReservationNotFoundException.class,
				() -> reservationService.getRoomTypeByReservationId(-1));
	}

	@Test
	void getRoomTypeByReservationId_whenReservationMissing_throws() {
		when(reservationDao.getReservationById(5)).thenReturn(Optional.empty());

		assertThrows(ReservationNotFoundException.class,
				() -> reservationService.getRoomTypeByReservationId(5));
	}

	@Test
	void getRoomTypeByReservationId_whenRoomTypeMissing_throwsRoomNotFoundException() {
		when(reservationDao.getReservationById(5)).thenReturn(Optional.of(sampleReservation(5, sampleRoom(1, true))));
		when(reservationDao.getRoomTypeByReservationId(5)).thenReturn(Optional.empty());

		assertThrows(RoomNotFoundException.class, () -> reservationService.getRoomTypeByReservationId(5));
	}

	@Test
	void getRoomTypeByReservationId_whenFound_returnsRoomTypeDetails() {
		when(reservationDao.getReservationById(5)).thenReturn(Optional.of(sampleReservation(5, sampleRoom(1, true))));
		RoomTypeDetailsEntity rt = sampleRoomType();
		when(reservationDao.getRoomTypeByReservationId(5)).thenReturn(Optional.of(rt));

		ResponseEntity<?> response = reservationService.getRoomTypeByReservationId(5);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		RoomTypeDetails dto = (RoomTypeDetails) response.getBody();
		assertEquals("Deluxe", dto.getType_name());
	}
}
