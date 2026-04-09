package com.hotel.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.dto.PaymentDetails;
import com.hotel.services.PaymentService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
	
	@Autowired
	PaymentService pay_service;
	
	private static Pageable defaultPage(int page, int size) {
		return PageRequest.of(page, size);
	}
	
	@GetMapping("/getAllPayments")
	public ResponseEntity<?> getAllPayments(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return pay_service.getAllPayment(defaultPage(page, size));
	}
	
	@GetMapping("/getPaymentByID/{pay_id}")
	public ResponseEntity<?> getPaymentByID(@PathVariable("pay_id") int pay_id) {
		return pay_service.getPaymentByID(pay_id);
	}
	
	/*Input is reservation ID*/
	@GetMapping("/getPaymentForReservation/{res_id}")
	public ResponseEntity<?> getPaymentForReservation(@PathVariable("res_id") int res_id) {
		return pay_service.getPaymentOfReservationByReservationID(res_id);
	}
	
	@PostMapping("/addPayment")
	public ResponseEntity<?> addPayment(@RequestBody PaymentDetails pd) {
		
		return pay_service.addPayment(pd);
	}
	
	@GetMapping("/getPaymentByStatus/{status}")
	public ResponseEntity<?> getPaymentByStatus(
			@PathVariable("status") String status,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return pay_service.getPaymentByStatus(status, defaultPage(page, size));
	}
	
	@GetMapping("/getPaymentByAmount/{amount}")
	public ResponseEntity<?> getPaymentByAmount(
			@PathVariable("amount") BigDecimal amount,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
	    return pay_service.getPaymentByAmount(amount, defaultPage(page, size));
	}
	@GetMapping("/getReservationByPayment/{id}")
	public ResponseEntity<?> getReservationByEntity(@PathVariable("id") int id) {
		return pay_service.getReservationByPayment(id);
	}
	
	@GetMapping("/getPaymentsByDate/{date}")
	public ResponseEntity<?> getPaymentsByDate(
			@PathVariable("date") String date,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return pay_service.getPaymentsByDate(date, defaultPage(page, size));
	}
	
	@PutMapping("/updatePaymentAmountByPaymentId/{id}/{amount}")
	public ResponseEntity<?> updatePaymentAmountByPaymentId(@PathVariable("id") int id,@PathVariable("amount") BigDecimal amount) {
		return pay_service.updatePaymentAmountByPaymentId(id, amount);
	}
	
	@PutMapping("/updatePaymentAmountByReservationId/{res_id}/{amount}")
	public ResponseEntity<?> updatePaymentAmountByReservationId(@PathVariable("res_id") int res_id,@PathVariable("amount") BigDecimal amount) {
		return pay_service.updatePaymentAmountByReservationId(res_id, amount);
	}
	
	@GetMapping("/getAllPaymentsWithinDateRange/{lower_bound_date}/{upper_bound_date}")
	public ResponseEntity<?> getAllPaymentsWithinDateRange(
			@PathVariable("lower_bound_date") String lower_bound_date,
			@PathVariable("upper_bound_date") String upper_bound_date,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return pay_service.getAllPaymentsWithinDateRange(lower_bound_date, upper_bound_date, defaultPage(page, size));
	}
	
	@GetMapping("/getAmountByRoomNumber/{room_no}")
	public ResponseEntity<?> getAmountByRoomNumber(@PathVariable("room_no") int room_no){
		return pay_service.getAmountByRoomNumber(room_no);
	}
	
	@GetMapping("/getAmountOfAllRoomNumber")
	public ResponseEntity<?> getAmountOfAllRoomNumber(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return pay_service.getTotalAmountPerRoom(defaultPage(page, size));
	}

	@GetMapping("/getTotalRevenue")
	public ResponseEntity<?> getTotalRevenue(){
		return pay_service.getTotalRevenue();
	}
	
	@GetMapping("/getMonthlyRevenue/{year}")
	public ResponseEntity<?> getMonthlyRevenue(@PathVariable("year") int year){
		return pay_service.getMonthlyRevenue(year);
	}
	
	@PutMapping("/updatePaymentStatusByPaymentId/{id}/{status}")
	public ResponseEntity<?> updatePaymentStatusByPaymentId(@PathVariable("id") int id, @PathVariable("status") String status) {
	    return pay_service.updatePaymentStatusByPaymentId(id, status);
	}
	
	@PutMapping("/updatePaymentDateByPaymentId/{id}/{date}")
	public ResponseEntity<?> updatePaymentDateByPaymentId(@PathVariable("id") int id, @PathVariable("date") String date) {
	    return pay_service.updatePaymentDateByPaymentId(id, date);
	}
	
	@GetMapping("/getTopPayments/{n}")
	public ResponseEntity<?> getTopPayments(@PathVariable("n") int n) {
	    return pay_service.getTopPayments(n);
	}
	
	@GetMapping("/getGuestsWhoSpentMoreThan/{amount}")
    public ResponseEntity<?> getGuestsWhoSpentMoreThan(@PathVariable("amount") BigDecimal amount) {
        return pay_service.getGuestsWhoSpentMoreThan(amount);
    }
	
	@GetMapping("/getRevenueByRoomType") 
	public ResponseEntity<?> getRevenueByRoomType() 
	{ 
		return pay_service.getRevenueByRoomType(); 
	}

	@GetMapping("/getPaymentHistoryByGuestEmail/{guest_email}")
	public ResponseEntity<?> getPaymentHistoryByGuestEmailPath(
			@PathVariable("guest_email") String guest_email,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return pay_service.getPaymentHistoryByGuestEmail(guest_email, defaultPage(page, size));
	}

}
