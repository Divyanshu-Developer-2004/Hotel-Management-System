package com.hotel.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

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

@Service
public class ReservationService {

	@Autowired
	private ReservationDao reservationDao;

	@Autowired
	private ModelMapper modelMapper;

	@Autowired
	private RoomDao roomDao; // for fetching room and updating the availability
	
	private <T> Page<T> clampToLastPageIfOutOfBounds(Pageable pageable, Page<T> page, Function<Pageable, Page<T>> fetchPage) {
		if (!page.isEmpty() || page.getTotalElements() == 0 || pageable.getPageNumber() <= 0) {
			return page;
		}
		int lastPageIndex = Math.max(0, page.getTotalPages() - 1);
		if (lastPageIndex == pageable.getPageNumber()) {
			return page;
		}
		return fetchPage.apply(pageable.withPage(lastPageIndex));
	}

	// Entity → DTO (explicit: ModelMapper does not map reservationId → reservation_id)
	private ReservationDto toDto(ReservationDetailsEntity entity) {
		ReservationDto dto = new ReservationDto();
		dto.setReservation_id(entity.getReservationId());
		dto.setGuest_name(entity.getGuest_name());
		dto.setGuest_email(entity.getGuest_email());
		dto.setGuest_phone(entity.getGuest_phone());
		dto.setCheck_in_date(entity.getCheck_in_date());
		dto.setCheck_out_date(entity.getCheck_out_date());
		if (entity.getRoom() != null) {
			dto.setRoom_id(entity.getRoom().getRoom_id());
		}
		return dto;
	}

	// DTO → Entity
	private ReservationDetailsEntity toEntity(ReservationDto dto) {
		ReservationDetailsEntity entity = modelMapper.map(dto, ReservationDetailsEntity.class);
		if (dto.getReservation_id() != null) {
			entity.setReservationId(dto.getReservation_id());
		}
		return entity;
	}

	public ResponseEntity<Page<ReservationDto>> reservationGet(Pageable pageable) {
		Page<ReservationDetailsEntity> entityPage = reservationDao.getAllReservations(pageable);
		entityPage = clampToLastPageIfOutOfBounds(pageable, entityPage, reservationDao::getAllReservations);

		Page<ReservationDto> dtoPage = entityPage.map(this::toDto);

		return new ResponseEntity<>(dtoPage, HttpStatus.FOUND);
	}

	public ResponseEntity<?> reservationById(int id) {
		Optional<ReservationDetailsEntity> entity = reservationDao.getReservationById(id);

		if (entity.isPresent()) {
			return new ResponseEntity<ReservationDto>(toDto(entity.get()), HttpStatus.FOUND);
		}

		throw new ReservationNotFoundException(id);
	}

	public ResponseEntity<Page<ReservationDto>> reservationByGuestMail(String email, Pageable pageable) {
		Page<ReservationDetailsEntity> entityPage = reservationDao.getByGuestEmail(email, pageable);
		entityPage = clampToLastPageIfOutOfBounds(pageable, entityPage, p -> reservationDao.getByGuestEmail(email, p));

		if (entityPage.isEmpty()) {
			throw new NoReservationsFoundException("guest mail: " + email);
		}

		Page<ReservationDto> dtoPage = entityPage.map(this::toDto);

		return new ResponseEntity<>(dtoPage, HttpStatus.FOUND);
	}

	public ResponseEntity<Page<ReservationDto>> reservationByRoomId(int id, Pageable pageable) {
		RoomDetailsEntity room = roomDao.getRoomDetailsById(id);
		if (room == null) {
			throw new RoomNotFoundException(id);
		}
		Page<ReservationDetailsEntity> entityPage = reservationDao.getByRoomId(id, pageable);
		entityPage = clampToLastPageIfOutOfBounds(pageable, entityPage, p -> reservationDao.getByRoomId(id, p));

		if (entityPage.isEmpty()) {
			throw new NoReservationsFoundException("room id: " + id);
		}

		Page<ReservationDto> dtoPage = entityPage.map(this::toDto);

		return new ResponseEntity<>(dtoPage, HttpStatus.FOUND);
	}

	public ResponseEntity<?> addReservation(ReservationDto dto) {
		// checks if phone number is valid or not
		if (dto.getGuest_phone() == null || dto.getGuest_phone().trim().isEmpty()
				|| !dto.getGuest_phone().matches("\\d{10}")) {
			throw new InvalidPhoneNumberException();
		}

		// check room_id is present in the request
		if (dto.getRoom_id() == null || dto.getRoom_id().toString().isEmpty()) {
			throw new RoomIdRequiredException();
		}

		if (dto.getCheck_in_date() != null && dto.getCheck_out_date() != null
				&& dto.getCheck_out_date().isBefore(dto.getCheck_in_date())) {
			throw new InvalidReservationDateOrderException();
		}

		// check room exists in DB or not
		RoomDetailsEntity room = roomDao.getRoomDetailsById(dto.getRoom_id());
		if (room == null) {
			throw new RoomNotFoundException(dto.getRoom_id());
		}
		// check room is available or not
		if (!room.is_available()) {
			if (!reservationDao.getCheckOutDate(dto.getCheck_in_date(), dto.getRoom_id()).isEmpty()) {
				throw new RoomNotAvailableException(dto.getRoom_id());
			}

		}
//		//marking available room as unavailable
//		roomDao.updateRoomAvailibility(dto.getRoom_id(), false);

		ReservationDetailsEntity entity = toEntity(dto);
		entity.setRoom(room);

		ReservationDetailsEntity saved = reservationDao.saveReservation(entity);
		return new ResponseEntity<ReservationDto>(toDto(saved), HttpStatus.OK);
	}

	public ResponseEntity<String> updatePhone(int id, String phone) {
		if (phone == null || phone.trim().isEmpty() || !phone.matches("\\d{10}")) {
			throw new InvalidPhoneNumberException();
		}
		int rows = reservationDao.updatePhoneById(id, phone);

		if (rows > 0) {
			return new ResponseEntity<String>("SUCCESS: Phone updated for reservation ID " + id, HttpStatus.ACCEPTED);
		} else {
			throw new ReservationNotFoundException(id);
		}
	}

	public ResponseEntity<?> getReservationsInSpecificDateRange(LocalDate start_date, LocalDate end_date, Pageable pageable) {
		if (start_date.isAfter(end_date)) {
			return ResponseEntity.badRequest().body("Start date must be before end date");
		}
		Page<ReservationDetailsEntity> reservations = reservationDao.getReservationsInDateRange(start_date, end_date, pageable);
		reservations = clampToLastPageIfOutOfBounds(pageable, reservations,
				p -> reservationDao.getReservationsInDateRange(start_date, end_date, p));

		if (reservations.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No reservations found in the given range");
		}

		Page<ReservationResponseDTO> reservationsOfSpecificdateRange = reservations.map(reservation -> {
			ReservationResponseDTO dto = new ReservationResponseDTO();
			dto.setGuest_name(reservation.getGuest_name());
			dto.setCheck_in_date(reservation.getCheck_in_date());
			dto.setCheck_out_date(reservation.getCheck_out_date());
			dto.setRoom_number(reservation.getRoom().getRoom_number());
			dto.setType_name(reservation.getRoom().getRoomType().getType_name());
			dto.setPrice_per_night(reservation.getRoom().getRoomType().getPrice_per_night());
			return dto;
		});

		return new ResponseEntity<>(reservationsOfSpecificdateRange, HttpStatus.FOUND);
	}

	public ResponseEntity<Page<ReservationResponseDTO>> getReservationsUsingCheckInDate(LocalDate check_in_date, Pageable pageable) {
		Page<ReservationDetailsEntity> reservationsByCheckInDate = reservationDao
				.findReservationsUsingCheckInDate(check_in_date, pageable);
		reservationsByCheckInDate = clampToLastPageIfOutOfBounds(pageable, reservationsByCheckInDate,
				p -> reservationDao.findReservationsUsingCheckInDate(check_in_date, p));
		if (reservationsByCheckInDate.isEmpty()) {
			throw new NoReservationsFoundException("the specific date " + check_in_date);
		}
		Page<ReservationResponseDTO> reservationsOfSpecificdateRange = reservationsByCheckInDate
				.map(reservation -> {
					ReservationResponseDTO dto = new ReservationResponseDTO();
					dto.setGuest_name(reservation.getGuest_name());
					dto.setCheck_in_date(reservation.getCheck_in_date());
					dto.setCheck_out_date(reservation.getCheck_out_date());
					dto.setRoom_number(reservation.getRoom().getRoom_number());
					dto.setType_name(reservation.getRoom().getRoomType().getType_name());
					dto.setPrice_per_night(reservation.getRoom().getRoomType().getPrice_per_night());
					return dto;
				});
		return new ResponseEntity<>(reservationsOfSpecificdateRange, HttpStatus.FOUND);
	}

	public ResponseEntity<Page<ReservationGuestInfoDto>> getReservationByGuestName(String guest_name, Pageable pageable) {
		Page<ReservationDetailsEntity> reservationsOfTheGuest = reservationDao.findReservationsByGuestName(guest_name, pageable);
		reservationsOfTheGuest = clampToLastPageIfOutOfBounds(pageable, reservationsOfTheGuest,
				p -> reservationDao.findReservationsByGuestName(guest_name, p));
		if (reservationsOfTheGuest.isEmpty()) {
			throw new NoReservationsFoundException(guest_name);
		}
		Page<ReservationGuestInfoDto> reservationsOfSpecificGuest = reservationsOfTheGuest
				.map(reservations -> {
					ReservationGuestInfoDto dto = new ReservationGuestInfoDto();
					dto.setGuest_name(reservations.getGuest_name());
					dto.setGuest_email(reservations.getGuest_email());
					dto.setGuest_phone(reservations.getGuest_phone());
					dto.setCheck_in_date(reservations.getCheck_in_date());
					dto.setCheck_out_date(reservations.getCheck_out_date());
					dto.setRoom_number(reservations.getRoom().getRoom_number());
					dto.setType_name(reservations.getRoom().getRoomType().getType_name());
					return dto;
				});
		return new ResponseEntity<>(reservationsOfSpecificGuest, HttpStatus.FOUND);
	}

	public ResponseEntity<Page<ReservationGuestInfoDto>> getUpcomingReservations(Pageable pageable) {
		Page<ReservationDetailsEntity> upcomingReservations = reservationDao.findTheUpcomingReservations(pageable);
		upcomingReservations = clampToLastPageIfOutOfBounds(pageable, upcomingReservations,
				reservationDao::findTheUpcomingReservations);
		if (upcomingReservations.isEmpty()) {
			throw new NoUpcomingReservationsFoundException("No Upcoming Reservations Found");
		}
		Page<ReservationGuestInfoDto> upcomingsToDto = upcomingReservations.map(reservations -> {
			ReservationGuestInfoDto dto = new ReservationGuestInfoDto();
			dto.setGuest_name(reservations.getGuest_name());
			dto.setGuest_email(reservations.getGuest_email());
			dto.setGuest_phone(reservations.getGuest_phone());
			dto.setCheck_in_date(reservations.getCheck_in_date());
			dto.setCheck_out_date(reservations.getCheck_out_date());
			dto.setRoom_number(reservations.getRoom().getRoom_number());
			dto.setType_name(reservations.getRoom().getRoomType().getType_name());
			return dto;
		});
		return new ResponseEntity<>(upcomingsToDto, HttpStatus.FOUND);
	}

	public ResponseEntity<?> updateCheckInAndCheckOutDate(int id, UpdateDateDto dto) {
		// Checking at least one date is provided
		if (dto.getCheck_in_date() == null && dto.getCheck_out_date() == null) {
			throw new IllegalArgumentException("At least one date (check_in_date or check_out_date) must be provided");
		}
		// Checking reservation exists using your DAO method name
		ReservationDetailsEntity existing = reservationDao.getReservationById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Reservation with ID " + id + " not found"));

		// checking if provided dates are same as existing (null-safe)
		if (dto.getCheck_in_date() != null && dto.getCheck_in_date().compareTo(existing.getCheck_in_date()) == 0) {
			throw new IllegalArgumentException("Check-in date is the same as the existing one, no update needed");
		}

		if (dto.getCheck_out_date() != null && dto.getCheck_out_date().compareTo(existing.getCheck_out_date()) == 0) {
			throw new IllegalArgumentException("Check-out date is the same as the existing one, no update needed");
		}
		// Resolving and updating final dates means if not provided in dto fallback to
		// existing value
		LocalDate finalCheckIn = dto.getCheck_in_date() != null ? dto.getCheck_in_date() : existing.getCheck_in_date();

		LocalDate finalCheckOut = dto.getCheck_out_date() != null ? dto.getCheck_out_date()
				: existing.getCheck_out_date();

		if (!finalCheckIn.isBefore(finalCheckOut)) {
			throw new IllegalArgumentException("Check-in date must be before check-out date");
		}

		// Now Calling the right DAO method based on what data updated
		if (dto.getCheck_in_date() != null && dto.getCheck_out_date() != null) {
			reservationDao.updateBothDates(id, finalCheckIn, finalCheckOut);

		} else if (dto.getCheck_in_date() != null) {
			reservationDao.updateCheckInDate(id, finalCheckIn);

		} else {
			reservationDao.updateCheckOutDate(id, finalCheckOut);
		}

		return new ResponseEntity<>(new UpdateDateDto(finalCheckIn, finalCheckOut), HttpStatus.ACCEPTED);
	}
	
	public ResponseEntity<?> getCurrentlyCheckedInGuests(Pageable pageable) {
	    Page<ReservationDetailsEntity> page = reservationDao.getCurrentlyCheckedInGuests(pageable);
	    page = clampToLastPageIfOutOfBounds(pageable, page, reservationDao::getCurrentlyCheckedInGuests);

	    if (page.isEmpty()) {
	        throw new EmptyDbNoDataException("No guests are currently checked in.");
	    }

	    Page<ReservationDto> result = page.map(this::toDto);

	    return new ResponseEntity<>(result, HttpStatus.FOUND);
	}
	
	public ResponseEntity<?> getReservationsExpiringToday(Pageable pageable) {
	    Page<ReservationDetailsEntity> page = reservationDao.getReservationsExpiringToday(pageable);
	    page = clampToLastPageIfOutOfBounds(pageable, page, reservationDao::getReservationsExpiringToday);

	    if (page.isEmpty()) {
	        throw new EmptyDbNoDataException("No reservations are expiring today.");
	    }

	    Page<ReservationDto> result = page.map(this::toDto);

	    return new ResponseEntity<>(result, HttpStatus.FOUND);
  }
  
	public ResponseEntity<?> getRoomTypeByReservationId(int reservationId) {
	    if (reservationId < 0) {
	        throw new ReservationNotFoundException(reservationId);
	    }

	    Optional<ReservationDetailsEntity> reservation = reservationDao.getReservationById(reservationId);
	    if (reservation.isEmpty()) {
	        throw new ReservationNotFoundException(reservationId);
	    }

	    RoomTypeDetailsEntity roomType = reservationDao.getRoomTypeByReservationId(reservationId)
	            .orElseThrow(() -> new RoomNotFoundException(reservationId));

	    RoomTypeDetails dto = modelMapper.map(roomType, RoomTypeDetails.class);

	    return new ResponseEntity<>(dto, HttpStatus.FOUND);
	}
}
