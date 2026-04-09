package com.hotel.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.dto.ReservationDto;
import com.hotel.dto.ReservationGuestInfoDto;
import com.hotel.dto.ReservationResponseDTO;
import com.hotel.dto.UpdateDateDto;
import com.hotel.services.ReservationService;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

	@Autowired
	private ReservationService service;

	@GetMapping("/getAllReservation")
	public ResponseEntity<Page<ReservationDto>> getAllReservations(
			@PageableDefault(size = 10, sort = "reservationId") Pageable pageable) {
		return service.reservationGet(pageable);
	}

	@GetMapping("/getReservationById/{id}")
	public ResponseEntity<?> getReservationById(@PathVariable("id") int id) {
		return service.reservationById(id);
	}

	@GetMapping("/getReservationByMail/{guest_email}")
	public ResponseEntity<Page<ReservationDto>> getReservationByGuestEmail(
			@PathVariable("guest_email") String guest_email,
			@PageableDefault(size = 10, sort = "reservationId") Pageable pageable) {
		return service.reservationByGuestMail(guest_email, pageable);
	}

	@GetMapping("/getAllReservationForSpecificRoom/{room_id}")
	public ResponseEntity<Page<ReservationDto>> getAllReservationForSpecificRoom(
			@PathVariable("room_id") int room_id,
			@PageableDefault(size = 10, sort = "reservationId") Pageable pageable) {
		return service.reservationByRoomId(room_id, pageable);
	}

	@PostMapping("/addReservation")
	public ResponseEntity<?> addReservation(@RequestBody ReservationDto reservationDto) {
		return service.addReservation(reservationDto);
	}

	@PatchMapping("/updatePhone/{id}/{phone}")
	public ResponseEntity<String> updatePhone(@PathVariable("id") int id, @PathVariable("phone") String phone) {
		return service.updatePhone(id, phone);
	}

	@GetMapping("/getReservationsByDateRange")
	public ResponseEntity<?> getReservationsBetweenSpecificRange(
			@RequestParam("startDate") LocalDate start,
			@RequestParam("endDate") LocalDate end,
			@PageableDefault(size = 10) Pageable pageable) {
		return service.getReservationsInSpecificDateRange(start, end, pageable);
	}

	@GetMapping("/getReservationsByCheckInDate")
	public ResponseEntity<Page<ReservationResponseDTO>> getReservationsByUsingCheckInDate(
			@RequestParam("CheckInDate") LocalDate check_in_date,
			@PageableDefault(size = 10) Pageable pageable) {
		return service.getReservationsUsingCheckInDate(check_in_date, pageable);
	}

	@GetMapping("/getReservationByGuestName/{guestName}")
	public ResponseEntity<Page<ReservationGuestInfoDto>> getReservationForSpecificGuest(
			@PathVariable("guestName") String guest_name,
			@PageableDefault(size = 10, sort = "reservationId") Pageable pageable) {
		return service.getReservationByGuestName(guest_name, pageable);
	}

	@GetMapping("/getUpcomingReservations")
	public ResponseEntity<Page<ReservationGuestInfoDto>> getFutureReservations(
			@PageableDefault(size = 10) Pageable pageable) {
		return service.getUpcomingReservations(pageable);
	}

	@PatchMapping("/updateCheckInAndCheckOutDate/{id}")
	public ResponseEntity<?> updateCheckInAndCheckOutDate(@PathVariable("id") int id, @RequestBody UpdateDateDto dto) {
		return service.updateCheckInAndCheckOutDate(id, dto);
	}
	
	@GetMapping("/getCurrentlyCheckedInGuests")
	public ResponseEntity<?> getCurrentlyCheckedInGuests(
			@PageableDefault(size = 10) Pageable pageable) {
	    return service.getCurrentlyCheckedInGuests(pageable);
	}
	
	@GetMapping("/getReservationsExpiringToday")
	public ResponseEntity<?> getReservationsExpiringToday(
			@PageableDefault(size = 10) Pageable pageable) {
	    return service.getReservationsExpiringToday(pageable);
  }
  
	@GetMapping("/getRoomTypeDetailsByReservationId/{reservationid}")
	public ResponseEntity<?> getRoomTypeByReservation(@PathVariable("reservationid") int id){
		return service.getRoomTypeByReservationId(id);
	}

}