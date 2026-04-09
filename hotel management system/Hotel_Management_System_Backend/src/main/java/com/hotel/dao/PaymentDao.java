package com.hotel.dao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.hotel.dto.PaymentGuestSpendingDto;
import com.hotel.dto.PaymentRoomTypeRevenueDto;
import com.hotel.entity.PaymentDetailsEntity;
import com.hotel.entity.ReservationDetailsEntity;
import com.hotel.repository.PaymentRepository;
import com.hotel.repository.ReservationRepository;

@Repository
public class PaymentDao {
	
	@Autowired
	PaymentRepository pay_repo;
	@Autowired
	ReservationRepository rev_repo;
	
	//1.
	public Page<PaymentDetailsEntity> getAllPayment(Pageable pageable) {
		return pay_repo.findAll(pageable);
	}
	
	//2.
	public Optional<PaymentDetailsEntity> getPaymentByID(int id) {
		return pay_repo.findById(id);
	}
	
	public Optional<PaymentDetailsEntity> getPaymentOfReservationByReservationID(int id) {
		List<PaymentDetailsEntity> payments = pay_repo.findByReservationByReservationID(id);
		if (payments == null || payments.isEmpty()) {
			return Optional.empty();
		}
		// Multiple payments can exist for one reservation; return latest by query order.
		return Optional.of(payments.get(0));
	}
	
	public PaymentDetailsEntity addPayment(PaymentDetailsEntity pde) {
		return pay_repo.save(pde);
	}
	
	public Optional<ReservationDetailsEntity> getReservationByID(int id) {
		return rev_repo.findById(id);
	}
	
	public Page<PaymentDetailsEntity> getPaymentbyStatus(String status,Pageable pageable)
	{
		return pay_repo.findByPaymentStatus(status,pageable);
	}
	
	public Page<PaymentDetailsEntity> getPaymentByAmount(BigDecimal amount, Pageable pageable) {
	    return pay_repo.findByPaymentAmount(amount, pageable);
	}
	
	public Optional<PaymentDetailsEntity> getReservationByPayment(int id) {
		return pay_repo.findByUsingPaymentId(id);
	}
	
	public Page<PaymentDetailsEntity> getPaymentsByDate(LocalDate date, Pageable pageable) {
		return pay_repo.findByPaymentDate(date, pageable);
	}
	
	public long updatePaymentAmountByPaymentId(int id,BigDecimal amount) {
		return pay_repo.updatePaymentAmountByPaymentId(id,amount);
	}
	
	public long updatePaymentAmountByReservationId(int res_id,BigDecimal amount){
		return pay_repo.updatePaymentAmountByReservationId(res_id, amount);
	}
	
	public Page<PaymentDetailsEntity> getAllPaymentsWithinDateRange(LocalDate lo_date, LocalDate up_date,
			Pageable pageable) {
		return pay_repo.findPaymentsWithinDateRange(lo_date, up_date, pageable);
	}
	
	public BigDecimal getAmountByRoomNumber(int room_no) {
		return pay_repo.getAmountByRoomNumber(room_no);
	}
	
	public List<PaymentDetailsEntity> getPaymentByRoomNo(int room_no) {
		return pay_repo.getPaymentByRoomNo(room_no);
	}
	
	public Page<Object[]> getTotalAmountPerRoom(Pageable pageable) {
		return pay_repo.getTotalAmountPerRoom(pageable);
	}
  
	public BigDecimal getTotalRevenue() {
		return pay_repo.getTotalRevenue();
	}
	
	public Page<PaymentDetailsEntity> getPaymenthistoryByGuestEmail(String guest_email, Pageable pageable) {
		return pay_repo.findPaymentHistoryByGuestEmail(guest_email, pageable);
	}
	
	public List<Object[]> getMonthlyrevenue(int year)
	{
		return pay_repo.getMonthlyRevenue(year);
	}
	
	public int updatePaymentStatusByPaymentId(int id, String status) {
	    return pay_repo.updatePaymentStatusByPaymentId(id, status);
	}
	
	public int updatePaymentDateByPaymentId(int id, LocalDate date)
	{
		return pay_repo.updatePaymentDateByPaymentId(id, date);
	}
	
	public List<PaymentDetailsEntity> getTopPayments(int n) {
	    return pay_repo.findTopPayments(n);
	}
	
	public List<PaymentGuestSpendingDto> getGuestsWhoSpentMoreThan(BigDecimal amount) {
	    return pay_repo.findGuestsWhoSpentMoreThan(amount);
	}
	
	public List<PaymentRoomTypeRevenueDto> getRevenueByRoomType() {
	    return pay_repo.findRevenueByRoomType();
	}
}
