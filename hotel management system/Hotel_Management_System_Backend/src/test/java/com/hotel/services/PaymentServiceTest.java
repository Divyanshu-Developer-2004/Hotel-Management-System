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

import com.hotel.dao.PaymentDao;
import com.hotel.dto.PaymentDetails;
import com.hotel.dto.PaymentGuestSpendingDto;
import com.hotel.dto.PaymentMonthlyRevenueDto;
import com.hotel.dto.PaymentRoomNumberAndAmountdto;
import com.hotel.dto.PaymentRoomTypeRevenueDto;
import com.hotel.dto.ReservationDto;
import com.hotel.entity.PaymentDetailsEntity;
import com.hotel.entity.ReservationDetailsEntity;
import com.hotel.entity.RoomDetailsEntity;
import com.hotel.exceptions.IdNotFoundInDbException;
import com.hotel.exceptions.InvalidIdException;
import com.hotel.exceptions.payment.EmptyDbNoDataException;
import com.hotel.exceptions.payment.InvalidAmountException;
import com.hotel.exceptions.payment.InvalidDateReangeException;
import com.hotel.exceptions.payment.InvalidInputException;
import com.hotel.exceptions.payment.PaymentNotFoundException;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

	@Mock
	private PaymentDao pay_dao;

	@Spy
	private ModelMapper mapper = new ModelMapper();

	@InjectMocks
	private PaymentService paymentService;

	private static ReservationDetailsEntity reservationWithRoom(int resId) {
		RoomDetailsEntity room = new RoomDetailsEntity();
		room.setRoom_id(7);
		room.setRoom_number(12);
		ReservationDetailsEntity res = new ReservationDetailsEntity();
		res.setReservationId(resId);
		res.setGuest_name("Guest");
		res.setGuest_email("g@example.com");
		res.setGuest_phone("1234567890");
		res.setCheck_in_date(LocalDate.of(2024, 1, 1));
		res.setCheck_out_date(LocalDate.of(2024, 1, 3));
		res.setRoom(room);
		return res;
	}

	private static PaymentDetailsEntity paymentWithReservation(int paymentId, int resId) {
		ReservationDetailsEntity res = reservationWithRoom(resId);
		return new PaymentDetailsEntity(paymentId, res, new BigDecimal("50.00"), LocalDate.of(2024, 2, 1), "PAID");
	}

	@Test
	void getAllPayment_whenEmpty_throwsEmptyDbNoDataException() {
		Page<PaymentDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(pay_dao.getAllPayment(any(Pageable.class))).thenReturn(empty);

		EmptyDbNoDataException ex = assertThrows(EmptyDbNoDataException.class,
				() -> paymentService.getAllPayment(PageRequest.of(0, 10)));

		assertEquals("No Data in Database.", ex.getException_message());
	}

	@Test
	void getAllPayment_whenData_returnsFound() {
		PaymentDetailsEntity entity = paymentWithReservation(1, 10);
		Page<PaymentDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(pay_dao.getAllPayment(any(Pageable.class))).thenReturn(page);

		ResponseEntity<Page<PaymentDetails>> response = paymentService.getAllPayment(PageRequest.of(0, 10));

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(10, response.getBody().getContent().get(0).getReservationID());
	}
	
	@Test
	void getAllPayment_whenRequestedPageOutOfBounds_returnsLastPage() {
		PaymentDetailsEntity entity = paymentWithReservation(1, 10);
		Pageable requested = PageRequest.of(6, 2);
		Page<PaymentDetailsEntity> outOfBounds = new PageImpl<>(Collections.emptyList(), requested, 3);
		Page<PaymentDetailsEntity> lastPage = new PageImpl<>(List.of(entity), PageRequest.of(1, 2), 3);
		when(pay_dao.getAllPayment(any(Pageable.class))).thenReturn(outOfBounds, lastPage);
		
		ResponseEntity<Page<PaymentDetails>> response = paymentService.getAllPayment(requested);
		
		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(1, response.getBody().getNumber());
		assertEquals(10, response.getBody().getContent().get(0).getReservationID());
		verify(pay_dao, times(2)).getAllPayment(any(Pageable.class));
	}

	@Test
	void getPaymentByID_whenNegativeId_throwsInvalidIdException() {
		when(pay_dao.getPaymentByID(-1)).thenReturn(Optional.empty());

		InvalidIdException ex = assertThrows(InvalidIdException.class,
				() -> paymentService.getPaymentByID(-1));

		assertEquals("Payment ID should be positive integer", ex.getException_message());
	}

	@Test
	void getPaymentByID_whenNotFound_throwsIdNotFoundInDbException() {
		when(pay_dao.getPaymentByID(99)).thenReturn(Optional.empty());

		assertThrows(IdNotFoundInDbException.class, () -> paymentService.getPaymentByID(99));
	}

	@Test
	void getPaymentByID_whenFound_returnsFound() {
		PaymentDetailsEntity entity = paymentWithReservation(3, 5);
		when(pay_dao.getPaymentByID(3)).thenReturn(Optional.of(entity));

		ResponseEntity<PaymentDetails> response = paymentService.getPaymentByID(3);

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(5, response.getBody().getReservationID());
	}

	@Test
	void getPaymentOfReservationByReservationID_whenNegative_throwsInvalidIdException() {
		when(pay_dao.getPaymentOfReservationByReservationID(-2)).thenReturn(Optional.empty());

		assertThrows(InvalidIdException.class,
				() -> paymentService.getPaymentOfReservationByReservationID(-2));
	}

	@Test
	void getPaymentOfReservationByReservationID_whenNotFound_throws() {
		when(pay_dao.getPaymentOfReservationByReservationID(8)).thenReturn(Optional.empty());

		assertThrows(IdNotFoundInDbException.class,
				() -> paymentService.getPaymentOfReservationByReservationID(8));
	}

	@Test
	void getPaymentOfReservationByReservationID_whenFound_returnsFound() {
		PaymentDetailsEntity entity = paymentWithReservation(1, 20);
		when(pay_dao.getPaymentOfReservationByReservationID(20)).thenReturn(Optional.of(entity));

		ResponseEntity<PaymentDetails> response = paymentService.getPaymentOfReservationByReservationID(20);

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(20, response.getBody().getReservationID());
	}

	@Test
	void addPayment_whenReservationIdNegative_throwsInvalidIdException() {
		PaymentDetails pd = new PaymentDetails(-1, new BigDecimal("10"), LocalDate.now(), "PAID");
		when(pay_dao.getReservationByID(-1)).thenReturn(Optional.empty());

		assertThrows(InvalidIdException.class, () -> paymentService.addPayment(pd));
	}

	@Test
	void addPayment_whenReservationMissing_throwsIdNotFoundInDbException() {
		PaymentDetails pd = new PaymentDetails(5, new BigDecimal("10"), LocalDate.now(), "PAID");
		when(pay_dao.getReservationByID(5)).thenReturn(Optional.empty());

		assertThrows(IdNotFoundInDbException.class, () -> paymentService.addPayment(pd));
	}

	@Test
	void addPayment_whenAmountInvalid_throwsInvalidAmountException() {
		PaymentDetails pd = new PaymentDetails(5, BigDecimal.ZERO, LocalDate.now(), "PAID");
		when(pay_dao.getReservationByID(5)).thenReturn(Optional.of(reservationWithRoom(5)));

		InvalidAmountException ex = assertThrows(InvalidAmountException.class,
				() -> paymentService.addPayment(pd));

		assertEquals("Amount should be positive and non zero", ex.getException_message());
	}

	@Test
	void addPayment_whenValid_returnsOk() {
		PaymentDetails pd = new PaymentDetails(5, new BigDecimal("99.50"), LocalDate.of(2024, 3, 1), "PAID");
		when(pay_dao.getReservationByID(5)).thenReturn(Optional.of(reservationWithRoom(5)));

		ResponseEntity<String> response = paymentService.addPayment(pd);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals("Payment Added", response.getBody());
		verify(pay_dao).addPayment(any(PaymentDetailsEntity.class));
	}

	@Test
	void getPaymentByStatus_whenEmpty_throwsPaymentNotFoundException() {
		Page<PaymentDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(pay_dao.getPaymentbyStatus(eq("VOID"), any(Pageable.class))).thenReturn(empty);

		PaymentNotFoundException ex = assertThrows(PaymentNotFoundException.class,
				() -> paymentService.getPaymentByStatus("VOID", PageRequest.of(0, 10)));

		assertEquals("No payments found with status: VOID", ex.getMessage());
	}

	@Test
	void getPaymentByAmount_whenEmpty_throws() {
		BigDecimal amt = new BigDecimal("12.00");
		Page<PaymentDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(pay_dao.getPaymentByAmount(eq(amt), any(Pageable.class))).thenReturn(empty);

		PaymentNotFoundException ex = assertThrows(PaymentNotFoundException.class,
				() -> paymentService.getPaymentByAmount(amt, PageRequest.of(0, 10)));

		assertEquals("No payments found with amount: 12.00", ex.getMessage());
	}

	@Test
	void getReservationByPayment_whenMissing_throws() {
		when(pay_dao.getReservationByPayment(9)).thenReturn(Optional.empty());

		assertThrows(IdNotFoundInDbException.class, () -> paymentService.getReservationByPayment(9));
	}

	@Test
	void getReservationByPayment_whenFound_returnsReservationDto() {
		PaymentDetailsEntity entity = paymentWithReservation(1, 100);
		when(pay_dao.getReservationByPayment(1)).thenReturn(Optional.of(entity));

		ResponseEntity<?> response = paymentService.getReservationByPayment(1);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		ReservationDto dto = (ReservationDto) response.getBody();
		assertEquals(100, dto.getReservation_id());
		assertEquals(7, dto.getRoom_id());
	}

	@Test
	void getPaymentsByDate_whenEmpty_throwsEmptyDbNoDataException() {
		LocalDate d = LocalDate.of(2024, 5, 1);
		Page<PaymentDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(pay_dao.getPaymentsByDate(eq(d), any(Pageable.class))).thenReturn(empty);

		assertThrows(EmptyDbNoDataException.class,
				() -> paymentService.getPaymentsByDate("2024-05-01", PageRequest.of(0, 10)));
	}

	@Test
	void getPaymentsByDate_whenData_returnsFound() {
		PaymentDetailsEntity entity = paymentWithReservation(1, 2);
		Page<PaymentDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(pay_dao.getPaymentsByDate(eq(LocalDate.of(2024, 5, 1)), any(Pageable.class))).thenReturn(page);

		ResponseEntity<Page<PaymentDetails>> response = paymentService.getPaymentsByDate("2024-05-01",
				PageRequest.of(0, 10));

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
	}

	@Test
	void updatePaymentAmountByPaymentId_whenIdInvalid_throwsInvalidIdException() {
		assertThrows(InvalidIdException.class,
				() -> paymentService.updatePaymentAmountByPaymentId(0, new BigDecimal("10")));
	}

	@Test
	void updatePaymentAmountByPaymentId_whenAmountInvalid_throwsInvalidAmountException() {
		assertThrows(InvalidAmountException.class,
				() -> paymentService.updatePaymentAmountByPaymentId(1, BigDecimal.ZERO));
	}

	@Test
	void updatePaymentAmountByPaymentId_whenNoRow_throws() {
		when(pay_dao.updatePaymentAmountByPaymentId(3, new BigDecimal("20"))).thenReturn(0L);

		assertThrows(IdNotFoundInDbException.class,
				() -> paymentService.updatePaymentAmountByPaymentId(3, new BigDecimal("20")));
	}

	@Test
	void updatePaymentAmountByPaymentId_whenUpdated_returnsAccepted() {
		when(pay_dao.updatePaymentAmountByPaymentId(3, new BigDecimal("20"))).thenReturn(1L);

		ResponseEntity<String> response = paymentService.updatePaymentAmountByPaymentId(3, new BigDecimal("20"));

		assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
		assertEquals("Amount For Payment ID 3 is Updated Successfully", response.getBody());
	}

	@Test
	void updatePaymentAmountByReservationId_whenNoRow_throws() {
		when(pay_dao.updatePaymentAmountByReservationId(4, new BigDecimal("30"))).thenReturn(0L);

		assertThrows(IdNotFoundInDbException.class,
				() -> paymentService.updatePaymentAmountByReservationId(4, new BigDecimal("30")));
	}

	@Test
	void updatePaymentAmountByReservationId_whenUpdated_returnsAccepted() {
		when(pay_dao.updatePaymentAmountByReservationId(4, new BigDecimal("30"))).thenReturn(1L);

		ResponseEntity<String> response = paymentService.updatePaymentAmountByReservationId(4,
				new BigDecimal("30"));

		assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
		assertEquals("Amount For Reservation ID 4 is Updated Successfully", response.getBody());
	}

	@Test
	void getAllPaymentsWithinDateRange_whenRangeInvalid_throwsInvalidDateReangeException() {
		assertThrows(InvalidDateReangeException.class,
				() -> paymentService.getAllPaymentsWithinDateRange("2024-06-10", "2024-06-01",
						PageRequest.of(0, 10)));
	}

	@Test
	void getAllPaymentsWithinDateRange_whenEmpty_throwsEmptyDbNoDataException() {
		LocalDate lo = LocalDate.of(2024, 1, 1);
		LocalDate hi = LocalDate.of(2024, 12, 31);
		Page<PaymentDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(pay_dao.getAllPaymentsWithinDateRange(eq(lo), eq(hi), any(Pageable.class))).thenReturn(empty);

		assertThrows(EmptyDbNoDataException.class,
				() -> paymentService.getAllPaymentsWithinDateRange("2024-01-01", "2024-12-31",
						PageRequest.of(0, 10)));
	}

	@Test
	void getAmountByRoomNumber_whenInvalid_throwsInvalidIdException() {
		assertThrows(InvalidIdException.class, () -> paymentService.getAmountByRoomNumber(0));
	}

	@Test
	void getAmountByRoomNumber_whenNoPayments_throwsEmptyDbNoDataException() {
		when(pay_dao.getPaymentByRoomNo(5)).thenReturn(Collections.emptyList());

		assertThrows(EmptyDbNoDataException.class, () -> paymentService.getAmountByRoomNumber(5));
	}

	@Test
	void getAmountByRoomNumber_whenFound_returnsAmount() {
		when(pay_dao.getPaymentByRoomNo(5)).thenReturn(List.of(paymentWithReservation(1, 1)));
		when(pay_dao.getAmountByRoomNumber(5)).thenReturn(new BigDecimal("250.00"));

		ResponseEntity<BigDecimal> response = paymentService.getAmountByRoomNumber(5);

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(new BigDecimal("250.00"), response.getBody());
		verify(pay_dao, times(1)).getPaymentByRoomNo(5);
		verify(pay_dao, times(1)).getAmountByRoomNumber(5);
	}

	@Test
	void getTotalAmountPerRoom_whenEmpty_throws() {
		Page<Object[]> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(pay_dao.getTotalAmountPerRoom(any(Pageable.class))).thenReturn(empty);

		assertThrows(EmptyDbNoDataException.class,
				() -> paymentService.getTotalAmountPerRoom(PageRequest.of(0, 10)));
	}

	@Test
	void getTotalAmountPerRoom_whenData_mapsRows() {
		Object[] row = new Object[] { 101, new BigDecimal("500.00") };
		List<Object[]> rows = new ArrayList<>();
		rows.add(row);
		Page<Object[]> page = new PageImpl<>(rows, PageRequest.of(0, 10), 1);
		when(pay_dao.getTotalAmountPerRoom(any(Pageable.class))).thenReturn(page);

		ResponseEntity<Page<PaymentRoomNumberAndAmountdto>> response = paymentService
				.getTotalAmountPerRoom(PageRequest.of(0, 10));

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(101, response.getBody().getContent().get(0).getRoom_no());
		assertEquals(new BigDecimal("500.00"), response.getBody().getContent().get(0).getAmount());
	}

	@Test
	void getTotalRevenue_whenNull_throwsPaymentNotFoundException() {
		when(pay_dao.getTotalRevenue()).thenReturn(null);

		assertThrows(PaymentNotFoundException.class, () -> paymentService.getTotalRevenue());
	}

	@Test
	void getTotalRevenue_whenPresent_returnsStringBody() {
		when(pay_dao.getTotalRevenue()).thenReturn(new BigDecimal("10000.00"));

		ResponseEntity<String> response = paymentService.getTotalRevenue();

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals("Total Revenue : 10000.00", response.getBody());
	}

	@Test
	void getPaymentHistoryByGuestEmail_whenEmpty_throws() {
		Page<PaymentDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(pay_dao.getPaymenthistoryByGuestEmail(eq("a@b.com"), any(Pageable.class))).thenReturn(empty);

		assertThrows(PaymentNotFoundException.class,
				() -> paymentService.getPaymentHistoryByGuestEmail("a@b.com", PageRequest.of(0, 10)));
	}

	@Test
	void getMonthlyRevenue_whenEmpty_throws() {
		when(pay_dao.getMonthlyrevenue(2024)).thenReturn(Collections.emptyList());

		assertThrows(PaymentNotFoundException.class, () -> paymentService.getMonthlyRevenue(2024));
	}

	@Test
	void getMonthlyRevenue_whenData_returnsDtos() {
		List<Object[]> rows = new ArrayList<>();
		rows.add(new Object[] { 3, new BigDecimal("1000.00") });
		when(pay_dao.getMonthlyrevenue(2024)).thenReturn(rows);

		ResponseEntity<?> response = paymentService.getMonthlyRevenue(2024);

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		@SuppressWarnings("unchecked")
		List<PaymentMonthlyRevenueDto> body = (List<PaymentMonthlyRevenueDto>) response.getBody();
		assertEquals("March", body.get(0).getMonth());
		assertEquals(new BigDecimal("1000.00"), body.get(0).getTotalRevenue());
	}

	@Test
	void updatePaymentStatusByPaymentId_whenIdNegative_throws() {
		assertThrows(InvalidIdException.class,
				() -> paymentService.updatePaymentStatusByPaymentId(-1, "PAID"));
	}

	@Test
	void updatePaymentStatusByPaymentId_whenPaymentMissing_throws() {
		when(pay_dao.getPaymentByID(2)).thenReturn(Optional.empty());

		assertThrows(IdNotFoundInDbException.class,
				() -> paymentService.updatePaymentStatusByPaymentId(2, "PAID"));
	}

	@Test
	void updatePaymentStatusByPaymentId_whenValid_returnsOk() {
		when(pay_dao.getPaymentByID(2)).thenReturn(Optional.of(paymentWithReservation(2, 1)));

		ResponseEntity<?> response = paymentService.updatePaymentStatusByPaymentId(2, "REFUNDED");

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals("Payment Status Updated Successfully", response.getBody());
		verify(pay_dao).updatePaymentStatusByPaymentId(2, "REFUNDED");
	}

	@Test
	void updatePaymentDateByPaymentId_whenValid_returnsOk() {
		when(pay_dao.getPaymentByID(2)).thenReturn(Optional.of(paymentWithReservation(2, 1)));

		ResponseEntity<?> response = paymentService.updatePaymentDateByPaymentId(2, "2024-08-15");

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		verify(pay_dao).updatePaymentDateByPaymentId(eq(2), eq(LocalDate.of(2024, 8, 15)));
	}

	@Test
	void getTopPayments_whenNInvalid_throwsInvalidInputException() {
		InvalidInputException ex = assertThrows(InvalidInputException.class,
				() -> paymentService.getTopPayments(0));

		assertEquals("N should be a positive integer", ex.getString());
	}

	@Test
	void getTopPayments_whenEmpty_throwsPaymentNotFoundException() {
		when(pay_dao.getTopPayments(5)).thenReturn(Collections.emptyList());

		assertThrows(PaymentNotFoundException.class, () -> paymentService.getTopPayments(5));
	}

	@Test
	void getTopPayments_whenData_returnsList() {
		when(pay_dao.getTopPayments(2)).thenReturn(List.of(paymentWithReservation(1, 9), paymentWithReservation(2, 9)));

		ResponseEntity<?> response = paymentService.getTopPayments(2);

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		@SuppressWarnings("unchecked")
		List<PaymentDetails> body = (List<PaymentDetails>) response.getBody();
		assertEquals(2, body.size());
	}

	@Test
	void getGuestsWhoSpentMoreThan_whenAmountInvalid_throws() {
		assertThrows(InvalidAmountException.class,
				() -> paymentService.getGuestsWhoSpentMoreThan(BigDecimal.ZERO));
	}

	@Test
	void getGuestsWhoSpentMoreThan_whenEmpty_throws() {
		when(pay_dao.getGuestsWhoSpentMoreThan(new BigDecimal("100")))
				.thenReturn(Collections.emptyList());

		assertThrows(PaymentNotFoundException.class,
				() -> paymentService.getGuestsWhoSpentMoreThan(new BigDecimal("100")));
	}

	@Test
	void getGuestsWhoSpentMoreThan_whenData_returnsOk() {
		List<PaymentGuestSpendingDto> list = List.of(new PaymentGuestSpendingDto("a@b.com", "A", new BigDecimal("500")));
		when(pay_dao.getGuestsWhoSpentMoreThan(new BigDecimal("100"))).thenReturn(list);

		ResponseEntity<?> response = paymentService.getGuestsWhoSpentMoreThan(new BigDecimal("100"));

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(list, response.getBody());
	}

	@Test
	void getRevenueByRoomType_whenEmpty_throws() {
		when(pay_dao.getRevenueByRoomType()).thenReturn(Collections.emptyList());

		assertThrows(PaymentNotFoundException.class, () -> paymentService.getRevenueByRoomType());
	}

	@Test
	void getRevenueByRoomType_whenData_returnsOk() {
		List<PaymentRoomTypeRevenueDto> list = List
				.of(new PaymentRoomTypeRevenueDto("Suite", new BigDecimal("999.00")));
		when(pay_dao.getRevenueByRoomType()).thenReturn(list);

		ResponseEntity<?> response = paymentService.getRevenueByRoomType();

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(list, response.getBody());
	}
}
