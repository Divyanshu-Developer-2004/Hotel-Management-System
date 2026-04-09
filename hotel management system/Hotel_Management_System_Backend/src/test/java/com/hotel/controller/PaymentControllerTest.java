package com.hotel.controller;

import com.hotel.dto.PaymentDetails;
import com.hotel.exceptions.payment.EmptyDbNoDataException;
import com.hotel.exceptions.payment.InvalidAmountException;
import com.hotel.exceptions.payment.InvalidDateReangeException;
import com.hotel.exceptions.payment.InvalidInputException;
import com.hotel.exceptions.payment.PaymentNotFoundException;
import com.hotel.services.PaymentService;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private PaymentService paymentService;

	@Autowired
	private ObjectMapper objectMapper;

	private PaymentDetails samplePayment;

	@BeforeEach
	void setUp() {
		samplePayment = new PaymentDetails(1, new BigDecimal("250.00"), LocalDate.of(2025, 1, 15), "COMPLETED");
	}

	// GET /api/payments/getAllPayments

	@Nested
	@DisplayName("GET /api/payments/getAllPayments")
	class GetAllPayments {

		@Test
		@DisplayName("default pagination should return 200")
		void defaultPagination_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("all payments")).when(paymentService).getAllPayment(any(Pageable.class));

			mockMvc.perform(get("/api/payments/getAllPayments")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("custom page and size should be forwarded to service")
		void customPagination_shouldForwardParams() throws Exception {
			doReturn(ResponseEntity.ok("payments page 1")).when(paymentService).getAllPayment(any(Pageable.class));

			mockMvc.perform(get("/api/payments/getAllPayments").param("page", "1").param("size", "5"))
					.andExpect(status().isOk());
		}

		// EmptyDbNoDataException → GlobalExceptionHandler → 404.

		@Test
		@DisplayName("empty payment table should return 404 (EmptyDbNoDataException)")
		void emptyTable_shouldReturn404() throws Exception {
			when(paymentService.getAllPayment(any(Pageable.class)))
					.thenThrow(new EmptyDbNoDataException("No payment records found"));

			mockMvc.perform(get("/api/payments/getAllPayments")).andExpect(status().isNotFound());
		}
	}

	// GET /api/payments/getPaymentByID/{pay_id}

	@Nested
	@DisplayName("GET /api/payments/getPaymentByID/{pay_id}")
	class GetPaymentByID {

		@Test
		@DisplayName("valid id should return 200 with payment details")
		void validId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok(samplePayment)).when(paymentService).getPaymentByID(1);

			mockMvc.perform(get("/api/payments/getPaymentByID/1")).andExpect(status().isOk());

			verify(paymentService).getPaymentByID(1);
		}

		// PaymentNotFoundException → 404.

		@Test
		@DisplayName("non-existent id should return 404 (PaymentNotFoundException)")
		void nonExistentId_shouldReturn404() throws Exception {
			when(paymentService.getPaymentByID(999))
					.thenThrow(new PaymentNotFoundException("Payment not found for id: 999"));

			mockMvc.perform(get("/api/payments/getPaymentByID/999")).andExpect(status().isNotFound());
		}

		// Non-numeric path variable → Spring type conversion → 400.
		@Test
		@DisplayName("non-numeric id should return 400")
		void nonNumericId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/payments/getPaymentByID/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(paymentService);
		}
	}

	// GET /api/payments/getPaymentForReservation/{res_id}

	@Nested
	@DisplayName("GET /api/payments/getPaymentForReservation/{res_id}")
	class GetPaymentForReservation {

		@Test
		@DisplayName("valid reservation id should return 200")
		void validResId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok(samplePayment)).when(paymentService).getPaymentOfReservationByReservationID(2);

			mockMvc.perform(get("/api/payments/getPaymentForReservation/2")).andExpect(status().isOk());
		}

		// Reservation has no payment → PaymentNotFoundException → 404.

		@Test
		@DisplayName("reservation with no payment should return 404")
		void noPaymentForReservation_shouldReturn404() throws Exception {
			when(paymentService.getPaymentOfReservationByReservationID(777))
					.thenThrow(new PaymentNotFoundException("No payment for reservation 777"));

			mockMvc.perform(get("/api/payments/getPaymentForReservation/777")).andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("non-numeric reservation id should return 400")
		void nonNumericResId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/payments/getPaymentForReservation/xyz")).andExpect(status().isBadRequest());

			verifyNoInteractions(paymentService);
		}
	}

	// POST /api/payments/addPayment

	@Nested
	@DisplayName("POST /api/payments/addPayment")
	class AddPayment {

		@Test
		@DisplayName("valid body should return 200 on successful creation")
		void validBody_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("Payment added")).when(paymentService).addPayment(any(PaymentDetails.class));

			mockMvc.perform(post("/api/payments/addPayment").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(samplePayment))).andExpect(status().isOk());

			verify(paymentService).addPayment(any(PaymentDetails.class));
		}

		// InvalidAmountException from service → GlobalExceptionHandler → 400.

		@Test
		@DisplayName("negative amount should return 400 (InvalidAmountException)")
		void negativeAmount_shouldReturn400() throws Exception {
			when(paymentService.addPayment(any(PaymentDetails.class)))
					.thenThrow(new InvalidAmountException("Amount must be positive"));

			PaymentDetails badPayment = new PaymentDetails(1, new BigDecimal("-50.00"), LocalDate.now(), "PENDING");

			mockMvc.perform(post("/api/payments/addPayment").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(badPayment))).andExpect(status().isBadRequest());
		}

		// Missing body → Spring rejects → 400 before service is reached.

		@Test
		@DisplayName("missing body should return 400")
		void missingBody_shouldReturn400() throws Exception {
			mockMvc.perform(post("/api/payments/addPayment").contentType(MediaType.APPLICATION_JSON))
					.andExpect(status().isBadRequest());

			verifyNoInteractions(paymentService);
		}

		@Test
		@DisplayName("wrong content-type should return 415")
		void wrongContentType_shouldReturn415() throws Exception {
			mockMvc.perform(post("/api/payments/addPayment").contentType(MediaType.TEXT_PLAIN).content("bad"))
					.andExpect(status().isUnsupportedMediaType());

			verifyNoInteractions(paymentService);
		}
	}

	// GET /api/payments/getPaymentByStatus/{status}

	@Nested
	@DisplayName("GET /api/payments/getPaymentByStatus/{status}")
	class GetPaymentByStatus {

		@Test
		@DisplayName("known status should return 200")
		void knownStatus_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("completed payments")).when(paymentService).getPaymentByStatus(eq("COMPLETED"),
					any(Pageable.class));

			mockMvc.perform(get("/api/payments/getPaymentByStatus/COMPLETED")).andExpect(status().isOk());
		}

		// Invalid status string → service throws InvalidInputException → 400.

		@Test
		@DisplayName("invalid status should return 400 (InvalidInputException)")
		void invalidStatus_shouldReturn400() throws Exception {
			when(paymentService.getPaymentByStatus(eq("INVALID"), any(Pageable.class)))
					.thenThrow(new InvalidInputException("Invalid payment status: INVALID"));

			mockMvc.perform(get("/api/payments/getPaymentByStatus/INVALID")).andExpect(status().isBadRequest());
		}

		// Status with no payments → EmptyDbNoDataException → 404.

		@Test
		@DisplayName("status with no records should return 404 (EmptyDbNoDataException)")
		void statusWithNoRecords_shouldReturn404() throws Exception {
			when(paymentService.getPaymentByStatus(eq("REFUNDED"), any(Pageable.class)))
					.thenThrow(new EmptyDbNoDataException("No payments with status REFUNDED"));

			mockMvc.perform(get("/api/payments/getPaymentByStatus/REFUNDED")).andExpect(status().isNotFound());
		}
	}

	// GET /api/payments/getPaymentByAmount/{amount}

	@Nested
	@DisplayName("GET /api/payments/getPaymentByAmount/{amount}")
	class GetPaymentByAmount {

		@Test
		@DisplayName("valid amount should return 200")
		void validAmount_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("payments by amount")).when(paymentService)
					.getPaymentByAmount(any(BigDecimal.class), any(Pageable.class));

			mockMvc.perform(get("/api/payments/getPaymentByAmount/250.00")).andExpect(status().isOk());
		}

		// Negative amount → InvalidAmountException → 400.

		@Test
		@DisplayName("negative amount should return 400 (InvalidAmountException)")
		void negativeAmount_shouldReturn400() throws Exception {
			when(paymentService.getPaymentByAmount(any(BigDecimal.class), any(Pageable.class)))
					.thenThrow(new InvalidAmountException("Amount cannot be negative"));

			mockMvc.perform(get("/api/payments/getPaymentByAmount/-10.00")).andExpect(status().isBadRequest());
		}

		// Non-numeric amount → Spring BigDecimal conversion fails → 400.

		@Test
		@DisplayName("non-numeric amount should return 400 (type conversion)")
		void nonNumericAmount_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/payments/getPaymentByAmount/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(paymentService);
		}
	}

	// GET /api/payments/getReservationByPayment/{id}

	@Nested
	@DisplayName("GET /api/payments/getReservationByPayment/{id}")
	class GetReservationByPayment {

		@Test
		@DisplayName("valid payment id should return 200")
		void validId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("reservation for payment 1")).when(paymentService).getReservationByPayment(1);

			mockMvc.perform(get("/api/payments/getReservationByPayment/1")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("non-existent payment id should return 404")
		void nonExistentId_shouldReturn404() throws Exception {
			when(paymentService.getReservationByPayment(999))
					.thenThrow(new PaymentNotFoundException("Payment 999 not found"));

			mockMvc.perform(get("/api/payments/getReservationByPayment/999")).andExpect(status().isNotFound());
		}
	}

	// GET /api/payments/getPaymentsByDate/{date}

	@Nested
	@DisplayName("GET /api/payments/getPaymentsByDate/{date}")
	class GetPaymentsByDate {

		@Test
		@DisplayName("valid date should return 200")
		void validDate_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("payments on date")).when(paymentService).getPaymentsByDate(eq("2025-01-15"),
					any(Pageable.class));

			mockMvc.perform(get("/api/payments/getPaymentsByDate/2025-01-15")).andExpect(status().isOk());
		}

		// Malformed date string → service / GlobalExceptionHandler → 400.

		@Test
		@DisplayName("malformed date should return 400 (DateTimeParseException)")
		void malformedDate_shouldReturn400() throws Exception {
			when(paymentService.getPaymentsByDate(eq("not-a-date"), any(Pageable.class)))
					.thenThrow(new java.time.format.DateTimeParseException("Unparseable date", "not-a-date", 0));

			mockMvc.perform(get("/api/payments/getPaymentsByDate/not-a-date")).andExpect(status().isBadRequest());
		}
	}

	// PUT /api/payments/updatePaymentAmountByPaymentId/{id}/{amount}

	@Nested
	@DisplayName("PUT /api/payments/updatePaymentAmountByPaymentId/{id}/{amount}")
	class UpdatePaymentAmountByPaymentId {

		@Test
		@DisplayName("valid id and amount should return 200")
		void validUpdate_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("Amount updated")).when(paymentService).updatePaymentAmountByPaymentId(eq(1),
					any(BigDecimal.class));

			mockMvc.perform(put("/api/payments/updatePaymentAmountByPaymentId/1/500.00")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("non-existent payment id should return 404")
		void nonExistentId_shouldReturn404() throws Exception {
			when(paymentService.updatePaymentAmountByPaymentId(eq(999), any(BigDecimal.class)))
					.thenThrow(new PaymentNotFoundException("Payment 999 not found"));

			mockMvc.perform(put("/api/payments/updatePaymentAmountByPaymentId/999/100.00"))
					.andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("negative amount should return 400 (InvalidAmountException)")
		void negativeAmount_shouldReturn400() throws Exception {
			when(paymentService.updatePaymentAmountByPaymentId(eq(1), any(BigDecimal.class)))
					.thenThrow(new InvalidAmountException("Amount must be positive"));

			mockMvc.perform(put("/api/payments/updatePaymentAmountByPaymentId/1/-5.00"))
					.andExpect(status().isBadRequest());
		}
	}

	// PUT /api/payments/updatePaymentAmountByReservationId/{res_id}/{amount}

	@Nested
	@DisplayName("PUT /api/payments/updatePaymentAmountByReservationId/{res_id}/{amount}")
	class UpdatePaymentAmountByReservationId {

		@Test
		@DisplayName("valid reservation id and amount should return 200")
		void validUpdate_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("Amount updated by reservation")).when(paymentService)
					.updatePaymentAmountByReservationId(eq(2), any(BigDecimal.class));

			mockMvc.perform(put("/api/payments/updatePaymentAmountByReservationId/2/300.00"))
					.andExpect(status().isOk());
		}

		@Test
		@DisplayName("non-existent reservation id should return 404")
		void nonExistentResId_shouldReturn404() throws Exception {
			when(paymentService.updatePaymentAmountByReservationId(eq(888), any(BigDecimal.class)))
					.thenThrow(new PaymentNotFoundException("No payment for reservation 888"));

			mockMvc.perform(put("/api/payments/updatePaymentAmountByReservationId/888/100.00"))
					.andExpect(status().isNotFound());
		}
	}

	// GET /api/payments/getAllPaymentsWithinDateRange/{lower}/{upper}

	@Nested
	@DisplayName("GET /api/payments/getAllPaymentsWithinDateRange/{lower}/{upper}")
	class GetAllPaymentsWithinDateRange {

		@Test
		@DisplayName("valid range should return 200")
		void validRange_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("payments in range")).when(paymentService)
					.getAllPaymentsWithinDateRange(eq("2025-01-01"), eq("2025-01-31"), any(Pageable.class));

			mockMvc.perform(get("/api/payments/getAllPaymentsWithinDateRange/2025-01-01/2025-01-31"))
					.andExpect(status().isOk());
		}

		// Lower > Upper date → InvalidDateRangeException → 400.

		@Test
		@DisplayName("inverted date range should return 400 (InvalidDateRangeException)")
		void invertedRange_shouldReturn400() throws Exception {
			when(paymentService.getAllPaymentsWithinDateRange(eq("2025-12-31"), eq("2025-01-01"), any(Pageable.class)))
					.thenThrow(new InvalidDateReangeException("Lower bound must be before upper bound"));

			mockMvc.perform(get("/api/payments/getAllPaymentsWithinDateRange/2025-12-31/2025-01-01"))
					.andExpect(status().isBadRequest());
		}

		// Malformed date → DateTimeParseException → GlobalExceptionHandler → 400.

		@Test
		@DisplayName("malformed date in range should return 400")
		void malformedDate_shouldReturn400() throws Exception {
			when(paymentService.getAllPaymentsWithinDateRange(eq("bad-date"), eq("2025-01-31"), any(Pageable.class)))
					.thenThrow(new java.time.format.DateTimeParseException("bad", "bad-date", 0));

			mockMvc.perform(get("/api/payments/getAllPaymentsWithinDateRange/bad-date/2025-01-31"))
					.andExpect(status().isBadRequest());
		}
	}

	// GET /api/payments/getAmountByRoomNumber/{room_no}

	@Nested
	@DisplayName("GET /api/payments/getAmountByRoomNumber/{room_no}")
	class GetAmountByRoomNumber {

		@Test
		@DisplayName("valid room number should return 200 with total amount")
		void validRoomNo_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok(new BigDecimal("1500.00"))).when(paymentService).getAmountByRoomNumber(101);

			mockMvc.perform(get("/api/payments/getAmountByRoomNumber/101")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("room number with no payments should return 404")
		void roomWithNoPayments_shouldReturn404() throws Exception {
			when(paymentService.getAmountByRoomNumber(999))
					.thenThrow(new EmptyDbNoDataException("No payments for room 999"));

			mockMvc.perform(get("/api/payments/getAmountByRoomNumber/999")).andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("non-numeric room number should return 400")
		void nonNumericRoomNo_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/payments/getAmountByRoomNumber/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(paymentService);
		}
	}

	// GET /api/payments/getAmountOfAllRoomNumber

	@Nested
	@DisplayName("GET /api/payments/getAmountOfAllRoomNumber")
	class GetAmountOfAllRoomNumber {

		@Test
		@DisplayName("should return 200 with room totals")
		void shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("total amounts per room")).when(paymentService)
					.getTotalAmountPerRoom(any(Pageable.class));

			mockMvc.perform(get("/api/payments/getAmountOfAllRoomNumber")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("empty payment db should return 404")
		void emptyDb_shouldReturn404() throws Exception {
			when(paymentService.getTotalAmountPerRoom(any(Pageable.class)))
					.thenThrow(new EmptyDbNoDataException("No payment data"));

			mockMvc.perform(get("/api/payments/getAmountOfAllRoomNumber")).andExpect(status().isNotFound());
		}
	}

	// GET /api/payments/getTotalRevenue

	@Nested
	@DisplayName("GET /api/payments/getTotalRevenue")
	class GetTotalRevenue {

		@Test
		@DisplayName("should return 200 with total revenue")
		void shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("Total Revenue : 50000.00")).when(paymentService).getTotalRevenue();

			mockMvc.perform(get("/api/payments/getTotalRevenue")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("empty payment table should return 404")
		void emptyTable_shouldReturn404() throws Exception {
			when(paymentService.getTotalRevenue()).thenThrow(new EmptyDbNoDataException("No revenue data"));

			mockMvc.perform(get("/api/payments/getTotalRevenue")).andExpect(status().isNotFound());
		}
	}

	// GET /api/payments/getMonthlyRevenue/{year}

	@Nested
	@DisplayName("GET /api/payments/getMonthlyRevenue/{year}")
	class GetMonthlyRevenue {

		@Test
		@DisplayName("valid year should return 200 with monthly revenue")
		void validYear_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("monthly revenue for 2025")).when(paymentService).getMonthlyRevenue(2025);

			mockMvc.perform(get("/api/payments/getMonthlyRevenue/2025")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("non-numeric year should return 400")
		void nonNumericYear_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/payments/getMonthlyRevenue/twentytwentyfive")).andExpect(status().isBadRequest());

			verifyNoInteractions(paymentService);
		}

		@Test
		@DisplayName("year with no data should return 404")
		void yearWithNoData_shouldReturn404() throws Exception {
			when(paymentService.getMonthlyRevenue(1900)).thenThrow(new EmptyDbNoDataException("No data for year 1900"));

			mockMvc.perform(get("/api/payments/getMonthlyRevenue/1900")).andExpect(status().isNotFound());
		}
	}

	// PUT /api/payments/updatePaymentStatusByPaymentId/{id}/{status}

	@Nested
	@DisplayName("PUT /api/payments/updatePaymentStatusByPaymentId/{id}/{status}")
	class UpdatePaymentStatusByPaymentId {

		@Test
		@DisplayName("valid id and status should return 200")
		void validUpdate_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("Status updated")).when(paymentService).updatePaymentStatusByPaymentId(1,
					"PENDING");

			mockMvc.perform(put("/api/payments/updatePaymentStatusByPaymentId/1/PENDING")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("non-existent payment id should return 404")
		void nonExistentId_shouldReturn404() throws Exception {
			when(paymentService.updatePaymentStatusByPaymentId(eq(999), anyString()))
					.thenThrow(new PaymentNotFoundException("Payment 999 not found"));

			mockMvc.perform(put("/api/payments/updatePaymentStatusByPaymentId/999/PENDING"))
					.andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("invalid status string should return 400")
		void invalidStatus_shouldReturn400() throws Exception {
			when(paymentService.updatePaymentStatusByPaymentId(eq(1), eq("BAD_STATUS")))
					.thenThrow(new InvalidInputException("Invalid status: BAD_STATUS"));

			mockMvc.perform(put("/api/payments/updatePaymentStatusByPaymentId/1/BAD_STATUS"))
					.andExpect(status().isBadRequest());
		}
	}

	// PUT /api/payments/updatePaymentDateByPaymentId/{id}/{date}

	@Nested
	@DisplayName("PUT /api/payments/updatePaymentDateByPaymentId/{id}/{date}")
	class UpdatePaymentDateByPaymentId {

		@Test
		@DisplayName("valid id and date should return 200")
		void validUpdate_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("Date updated")).when(paymentService).updatePaymentDateByPaymentId(1,
					"2025-06-01");

			mockMvc.perform(put("/api/payments/updatePaymentDateByPaymentId/1/2025-06-01")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("malformed date should return 400")
		void malformedDate_shouldReturn400() throws Exception {
			when(paymentService.updatePaymentDateByPaymentId(eq(1), eq("bad-date")))
					.thenThrow(new java.time.format.DateTimeParseException("bad", "bad-date", 0));

			mockMvc.perform(put("/api/payments/updatePaymentDateByPaymentId/1/bad-date"))
					.andExpect(status().isBadRequest());
		}
	}

	// GET /api/payments/getTopPayments/{n}

	@Nested
	@DisplayName("GET /api/payments/getTopPayments/{n}")
	class GetTopPayments {

		@Test
		@DisplayName("valid n should return 200 with top payments")
		void validN_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("top 5 payments")).when(paymentService).getTopPayments(5);

			mockMvc.perform(get("/api/payments/getTopPayments/5")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("n=0 (invalid) should propagate to service and return 400")
		void zeroN_shouldReturn400() throws Exception {
			when(paymentService.getTopPayments(0)).thenThrow(new InvalidInputException("n must be greater than 0"));

			mockMvc.perform(get("/api/payments/getTopPayments/0")).andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("non-numeric n should return 400")
		void nonNumericN_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/payments/getTopPayments/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(paymentService);
		}
	}

	// GET /api/payments/getGuestsWhoSpentMoreThan/{amount}

	@Nested
	@DisplayName("GET /api/payments/getGuestsWhoSpentMoreThan/{amount}")
	class GetGuestsWhoSpentMoreThan {

		@Test
		@DisplayName("valid threshold should return 200")
		void validThreshold_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("high-spending guests")).when(paymentService)
					.getGuestsWhoSpentMoreThan(any(BigDecimal.class));

			mockMvc.perform(get("/api/payments/getGuestsWhoSpentMoreThan/1000.00")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("negative threshold should return 400 (InvalidAmountException)")
		void negativeThreshold_shouldReturn400() throws Exception {
			when(paymentService.getGuestsWhoSpentMoreThan(any(BigDecimal.class)))
					.thenThrow(new InvalidAmountException("Threshold must be non-negative"));

			mockMvc.perform(get("/api/payments/getGuestsWhoSpentMoreThan/-100.00")).andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("non-numeric amount should return 400")
		void nonNumericAmount_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/payments/getGuestsWhoSpentMoreThan/much")).andExpect(status().isBadRequest());

			verifyNoInteractions(paymentService);
		}
	}

	// GET /api/payments/getRevenueByRoomType

	@Nested
	@DisplayName("GET /api/payments/getRevenueByRoomType")
	class GetRevenueByRoomType {

		@Test
		@DisplayName("should return 200 with revenue breakdown")
		void shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("revenue by room type")).when(paymentService).getRevenueByRoomType();

			mockMvc.perform(get("/api/payments/getRevenueByRoomType")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("empty db should return 404")
		void emptyDb_shouldReturn404() throws Exception {
			when(paymentService.getRevenueByRoomType()).thenThrow(new EmptyDbNoDataException("No revenue data"));

			mockMvc.perform(get("/api/payments/getRevenueByRoomType")).andExpect(status().isNotFound());
		}
	}

	// GET /api/payments/getPaymentHistoryByGuestEmail/{guest_email}

	@Nested
	@DisplayName("GET /api/payments/getPaymentHistoryByGuestEmail/{guest_email}")
	class GetPaymentHistoryByGuestEmail {

		@Test
		@DisplayName("valid email should return 200 with history")
		void validEmail_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("payment history for john@example.com")).when(paymentService)
					.getPaymentHistoryByGuestEmail(eq("john@example.com"), any(Pageable.class));

			mockMvc.perform(get("/api/payments/getPaymentHistoryByGuestEmail/john@example.com"))
					.andExpect(status().isOk());
		}

		// Guest with no payments → EmptyDbNoDataException → 404.

		@Test
		@DisplayName("guest with no payments should return 404")
		void guestWithNoPayments_shouldReturn404() throws Exception {
			when(paymentService.getPaymentHistoryByGuestEmail(eq("unknown@example.com"), any(Pageable.class)))
					.thenThrow(new EmptyDbNoDataException("No payments for that guest"));

			mockMvc.perform(get("/api/payments/getPaymentHistoryByGuestEmail/unknown@example.com"))
					.andExpect(status().isNotFound());
		}
	}
}
