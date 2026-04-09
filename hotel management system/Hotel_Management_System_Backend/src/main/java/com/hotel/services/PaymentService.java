package com.hotel.services;

import java.math.BigDecimal;
import java.time.LocalDate;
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

import com.hotel.dao.PaymentDao;
import com.hotel.dto.PaymentDetails;
import com.hotel.dto.PaymentGuestSpendingDto;
import com.hotel.dto.PaymentMonthlyRevenueDto;
import com.hotel.dto.PaymentRoomNumberAndAmountdto;
import com.hotel.dto.ReservationDto;
import com.hotel.dto.PaymentRoomTypeRevenueDto;
import com.hotel.entity.PaymentDetailsEntity;
import com.hotel.entity.ReservationDetailsEntity;
import com.hotel.exceptions.IdNotFoundInDbException;
import com.hotel.exceptions.InvalidIdException;
import com.hotel.exceptions.payment.EmptyDbNoDataException;
import com.hotel.exceptions.payment.InvalidAmountException;
import com.hotel.exceptions.payment.PaymentNotFoundException;
import com.hotel.exceptions.payment.InvalidDateReangeException;
import com.hotel.exceptions.payment.InvalidInputException;

@Service
public class PaymentService {
	@Autowired
	private PaymentDao pay_dao;
	@Autowired
	private ModelMapper mapper;
	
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
	
	private Page<PaymentDetails> toPaymentDetailsPage(Page<PaymentDetailsEntity> page) {
		return page.map(pay -> {
			PaymentDetails pd = mapper.map(pay, PaymentDetails.class);
			pd.setReservationID(pay.getReservation().getReservationId());
			return pd;
		});
	}
	
	public ResponseEntity<Page<PaymentDetails>> getAllPayment(Pageable pageable) {
		Page<PaymentDetailsEntity> pde_page = pay_dao.getAllPayment(pageable);
		pde_page = clampToLastPageIfOutOfBounds(pageable, pde_page, pay_dao::getAllPayment);
		if (pde_page.getTotalElements() == 0) {
			throw new EmptyDbNoDataException("No Data in Database.");
		}
		return new ResponseEntity<>(toPaymentDetailsPage(pde_page), HttpStatus.FOUND);
	}
	
	public ResponseEntity<PaymentDetails> getPaymentByID(int id) {
		
		Optional<PaymentDetailsEntity> pde_wrapper = pay_dao.getPaymentByID(id);
		if(id<0) {
			throw new InvalidIdException("Payment ID should be positive integer");
		}
		if(pde_wrapper.isEmpty()) {
			throw new IdNotFoundInDbException("No such Payment ID in Database....Give another ID");
		}
		PaymentDetailsEntity pde = pde_wrapper.get();
		PaymentDetails pd = mapper.map(pde, PaymentDetails.class);
		pd.setReservationID(pde.getReservation().getReservationId());
		return new ResponseEntity<PaymentDetails>(pd,HttpStatus.FOUND);
		
	}
	
	public ResponseEntity<PaymentDetails> getPaymentOfReservationByReservationID(int res_id){
		
		Optional<PaymentDetailsEntity> pde_wrapper = pay_dao.getPaymentOfReservationByReservationID(res_id);
		if(res_id<0) {
			throw new InvalidIdException("Reservation ID should be positive integer");
		}
		if(pde_wrapper.isEmpty()) {
			throw new IdNotFoundInDbException("No such Reservation ID in Database....Give another Reservation ID");
		}
		PaymentDetailsEntity pde = pde_wrapper.get();
		PaymentDetails pd = mapper.map(pde, PaymentDetails.class);
		pd.setReservationID(pde.getReservation().getReservationId());
		return new ResponseEntity<PaymentDetails>(pd,HttpStatus.FOUND);
	}
	
	public ResponseEntity<String> addPayment(PaymentDetails pd) {
		Optional<ReservationDetailsEntity> rde_wrapper = pay_dao.getReservationByID(pd.getReservationID());
		if(pd.getReservationID()<0) {
			throw new InvalidIdException("Reservation ID should be positive integer");
		}
		if(rde_wrapper.isEmpty()) {
			throw new IdNotFoundInDbException("No such Reservation ID in Database....Give another Reservation ID");
		}
		if(pd.getAmount().doubleValue()<=0) {
			throw new InvalidAmountException("Amount should be positive and non zero");
		}
		ReservationDetailsEntity rde = rde_wrapper.get();
		PaymentDetailsEntity pde = mapper.map(pd, PaymentDetailsEntity.class);
		pde.setReservation(rde);
		pde.setPayment_status(pd.getPayment_status());
		pay_dao.addPayment(pde);
		return new ResponseEntity<String>("Payment Added",HttpStatus.OK);
	}
	
	
	public ResponseEntity<Page<PaymentDetails>> getPaymentByStatus(String status, Pageable pageable) {
	    Page<PaymentDetailsEntity> pde_page = pay_dao.getPaymentbyStatus(status, pageable);
	    pde_page = clampToLastPageIfOutOfBounds(pageable, pde_page, p -> pay_dao.getPaymentbyStatus(status, p));

	    if (pde_page.getTotalElements() == 0) {
	        throw new PaymentNotFoundException("No payments found with status: " + status);
	    }

	    return new ResponseEntity<>(toPaymentDetailsPage(pde_page), HttpStatus.FOUND);
	}
	
	public ResponseEntity<Page<PaymentDetails>> getPaymentByAmount(BigDecimal amount, Pageable pageable) {
	    Page<PaymentDetailsEntity> pde_page = pay_dao.getPaymentByAmount(amount, pageable);
	    pde_page = clampToLastPageIfOutOfBounds(pageable, pde_page, p -> pay_dao.getPaymentByAmount(amount, p));
	    
	    if (pde_page.getTotalElements() == 0) {
	        throw new PaymentNotFoundException("No payments found with amount: " + amount);
	    }
	    
	    return new ResponseEntity<>(toPaymentDetailsPage(pde_page), HttpStatus.FOUND);
	}
	
	public ResponseEntity<?> getReservationByPayment(int id) {
		PaymentDetailsEntity entity = pay_dao.getReservationByPayment(id).orElseThrow(() -> new IdNotFoundInDbException("Review not found for ID: " + id));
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
	
	public ResponseEntity<Page<PaymentDetails>> getPaymentsByDate(String date, Pageable pageable) {
		LocalDate date_con = LocalDate.parse(date);
		Page<PaymentDetailsEntity> pde_page = pay_dao.getPaymentsByDate(date_con, pageable);
		pde_page = clampToLastPageIfOutOfBounds(pageable, pde_page, p -> pay_dao.getPaymentsByDate(date_con, p));
		if (pde_page.getTotalElements() == 0) {
			throw new EmptyDbNoDataException("No Data in Database.");
		}
		return new ResponseEntity<>(toPaymentDetailsPage(pde_page), HttpStatus.FOUND);
	}
	
	public ResponseEntity<String> updatePaymentAmountByPaymentId(int id,BigDecimal amount) {
		if(id<=0) {
			throw new InvalidIdException("ID is Invalid Please Enter Proper ID (ID Should be Positive Integer)");
		}
		if(amount.doubleValue()<=0) {
			throw new InvalidAmountException("Amount should be positive and non zero");
		}
		long result = pay_dao.updatePaymentAmountByPaymentId(id, amount);
		if(result==0) {
			throw new IdNotFoundInDbException("Payment ID Not Found....Try with another Payment ID");
		}
		
		return new ResponseEntity<String>("Amount For Payment ID "+id+" is Updated Successfully",HttpStatus.ACCEPTED);
	}
	
	public ResponseEntity<String> updatePaymentAmountByReservationId(int res_id,BigDecimal amount){
		if(res_id<=0) {
			throw new InvalidIdException("ID is Invalid Please Enter Proper ID (ID Should be Positive Integer)");
		}
		if(amount.doubleValue()<=0) {
			throw new InvalidAmountException("Amount should be positive and non zero");
		}
		long result = pay_dao.updatePaymentAmountByReservationId(res_id, amount);
		if(result==0) {
			throw new IdNotFoundInDbException("Reservation ID Not Found....Try with another Reservation ID");
		}
		
		return new ResponseEntity<String>("Amount For Reservation ID "+res_id+" is Updated Successfully",HttpStatus.ACCEPTED);
	}
	
	public ResponseEntity<Page<PaymentDetails>> getAllPaymentsWithinDateRange(String l_date, String u_date,
			Pageable pageable) {
		LocalDate lo_date = LocalDate.parse(l_date);
		LocalDate up_date = LocalDate.parse(u_date);
		
		if (up_date.compareTo(lo_date) <= 0) {
			throw new InvalidDateReangeException("Please Enter lower Bound First Then Upper Bound..");
		}
		Page<PaymentDetailsEntity> pde_page = pay_dao.getAllPaymentsWithinDateRange(lo_date, up_date, pageable);
		pde_page = clampToLastPageIfOutOfBounds(pageable, pde_page,
				p -> pay_dao.getAllPaymentsWithinDateRange(lo_date, up_date, p));
		if (pde_page.getTotalElements() == 0) {
			throw new EmptyDbNoDataException("No such Payments Found");
		}
		
		return new ResponseEntity<>(toPaymentDetailsPage(pde_page), HttpStatus.FOUND);
	}
	
	public ResponseEntity<BigDecimal> getAmountByRoomNumber(int room_no) {
		if(room_no<=0) {
			throw new InvalidIdException("Room Number Should be Positive and Non Zero");
		}
		if(pay_dao.getPaymentByRoomNo(room_no).isEmpty()) {
			throw new EmptyDbNoDataException("No such Room Found");
		}
		return new ResponseEntity<BigDecimal>(pay_dao.getAmountByRoomNumber(room_no),HttpStatus.FOUND);
	}
	
	public ResponseEntity<Page<PaymentRoomNumberAndAmountdto>> getTotalAmountPerRoom(Pageable pageable) {
		Page<Object[]> rows = pay_dao.getTotalAmountPerRoom(pageable);
		rows = clampToLastPageIfOutOfBounds(pageable, rows, pay_dao::getTotalAmountPerRoom);

		if (rows.getTotalElements() == 0) {
			throw new EmptyDbNoDataException("There is no Data in Database");
		}

		Page<PaymentRoomNumberAndAmountdto> page = rows.map(
				amt -> new PaymentRoomNumberAndAmountdto((Integer) amt[0], (BigDecimal) amt[1]));
		return new ResponseEntity<>(page, HttpStatus.FOUND);
	}
  
	public ResponseEntity<String> getTotalRevenue()
	{
		BigDecimal revenue = pay_dao.getTotalRevenue();
		
		if(revenue == null)
		{
			throw new PaymentNotFoundException("No payment data found to calculate revenue");
		}
		
		return new ResponseEntity<String>("Total Revenue : " + revenue, HttpStatus.FOUND);
	}
	
	public ResponseEntity<Page<PaymentDetails>> getPaymentHistoryByGuestEmail(String guest_email,
			Pageable pageable) {
		Page<PaymentDetailsEntity> pde_page = pay_dao.getPaymenthistoryByGuestEmail(guest_email, pageable);
		pde_page = clampToLastPageIfOutOfBounds(pageable, pde_page,
				p -> pay_dao.getPaymenthistoryByGuestEmail(guest_email, p));
		if (pde_page.getTotalElements() == 0) {
			throw new PaymentNotFoundException("No payment history found for guest: " + guest_email);
		}
		
		return new ResponseEntity<>(toPaymentDetailsPage(pde_page), HttpStatus.FOUND);
	}
	
	public ResponseEntity<?> getMonthlyRevenue(int year) {
	    List<Object[]> results = pay_dao.getMonthlyrevenue(year);

	    if (results.isEmpty()) {
	        throw new PaymentNotFoundException("No revenue data found for year: " + year);
	    }

	    String[] monthNames = {"", "January", "February", "March", "April", "May", "June",
	                           "July", "August", "September", "October", "November", "December"};

	    List<PaymentMonthlyRevenueDto> response = results.stream().map(row -> {
	        int monthIndex = ((Number) row[0]).intValue();
	        BigDecimal total = (BigDecimal) row[1];
	        return new PaymentMonthlyRevenueDto(monthNames[monthIndex], total);
	    }).collect(Collectors.toList());

	    return new ResponseEntity<>(response, HttpStatus.FOUND);
	}
	
	public ResponseEntity<?> updatePaymentStatusByPaymentId(int id, String status) {
	    if (id < 0) {
	        throw new InvalidIdException("Payment ID should be positive integer");
	    }
	    Optional<PaymentDetailsEntity> pde_wrapper = pay_dao.getPaymentByID(id);
	    if (pde_wrapper.isEmpty()) {
	        throw new IdNotFoundInDbException("No such Payment ID in Database....Give another ID");
	    }
	    pay_dao.updatePaymentStatusByPaymentId(id, status);
	    return new ResponseEntity<>("Payment Status Updated Successfully", HttpStatus.ACCEPTED);
	}
	
	public ResponseEntity<?> updatePaymentDateByPaymentId(int id, String date) {
	    if (id < 0) {
	        throw new InvalidIdException("Payment ID should be positive integer");
	    }
	    Optional<PaymentDetailsEntity> pde_wrapper = pay_dao.getPaymentByID(id);
	    if (pde_wrapper.isEmpty()) {
	        throw new IdNotFoundInDbException("No such Payment ID in Database....Give another ID");
	    }
	    LocalDate parsedDate = LocalDate.parse(date);
	    pay_dao.updatePaymentDateByPaymentId(id, parsedDate);
	    return new ResponseEntity<>("Payment Date Updated Successfully", HttpStatus.ACCEPTED);
	}
	
	public ResponseEntity<?> getTopPayments(int n) {
		if (n <= 0) {
		    throw new InvalidInputException("N should be a positive integer");
		}

	    List<PaymentDetailsEntity> pde_list = pay_dao.getTopPayments(n);

	    if (pde_list.isEmpty()) {
	        throw new PaymentNotFoundException("No payment data found");
	    }

	    List<PaymentDetails> response = pde_list.stream().map(pay -> {
	        PaymentDetails pd = mapper.map(pay, PaymentDetails.class);
	        pd.setReservationID(pay.getReservation().getReservationId());
	        return pd;
	    }).collect(Collectors.toList());

	    return new ResponseEntity<>(response, HttpStatus.FOUND);
	}
	
	public ResponseEntity<?> getGuestsWhoSpentMoreThan(BigDecimal amount) {
	    if (amount.doubleValue() <= 0) {
	        throw new InvalidAmountException("Amount should be positive and non zero");
	    }

	    List<PaymentGuestSpendingDto> results = pay_dao.getGuestsWhoSpentMoreThan(amount);

	    if (results.isEmpty()) {
	        throw new PaymentNotFoundException("No guests found who spent more than: " + amount);
	    }

	    return new ResponseEntity<>(results, HttpStatus.FOUND);
	}
	
	public ResponseEntity<?> getRevenueByRoomType() {
	    List<PaymentRoomTypeRevenueDto> results = pay_dao.getRevenueByRoomType();

	    if (results.isEmpty()) {
	        throw new PaymentNotFoundException("No revenue data found for room types");
	    }

	    return new ResponseEntity<>(results, HttpStatus.FOUND);
	}
}
