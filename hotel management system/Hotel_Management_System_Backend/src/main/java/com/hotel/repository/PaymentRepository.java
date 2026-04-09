package com.hotel.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.hotel.dto.PaymentGuestSpendingDto;
import com.hotel.dto.PaymentRoomTypeRevenueDto;
import com.hotel.entity.PaymentDetailsEntity;
import com.hotel.entity.ReservationDetailsEntity;

public interface PaymentRepository extends JpaRepository<PaymentDetailsEntity, Integer> {
	
	@Query("SELECT p FROM PaymentDetailsEntity p WHERE p.reservation.reservationId = :reservationId ORDER BY p.payment_date DESC, p.payment_id DESC")
	List<PaymentDetailsEntity> findByReservationByReservationID(@Param("reservationId") int id);
	
	@Query("SELECT p FROM PaymentDetailsEntity p WHERE LOWER(p.payment_status) = LOWER(:status)")
	Page<PaymentDetailsEntity> findByPaymentStatus(@Param("status") String status,Pageable pageable);
	
	@Query("SELECT p FROM PaymentDetailsEntity p WHERE p.amount = :amount")
	Page<PaymentDetailsEntity> findByPaymentAmount(@Param("amount") BigDecimal amount, Pageable pageable);
	@Query("SELECT p FROM PaymentDetailsEntity p WHERE p.payment_id = :paymentId")
	Optional<PaymentDetailsEntity> findByUsingPaymentId(@Param("paymentId") int paymentId);
	@Query("SELECT p FROM PaymentDetailsEntity p WHERE p.payment_date = :date")
	Page<PaymentDetailsEntity> findByPaymentDate(@Param("date") LocalDate date, Pageable pageable);
	
	@Modifying
	@Transactional
	@Query("update PaymentDetailsEntity p set p.amount=:amt where p.payment_id=:id")
	long updatePaymentAmountByPaymentId(@Param("id") int id,@Param("amt") BigDecimal amt);
	
	@Modifying
	@Transactional
	@Query("update PaymentDetailsEntity p set p.amount=:amt where p.reservation.reservationId=:res_id")
	long updatePaymentAmountByReservationId(@Param("res_id") int res_id,@Param("amt") BigDecimal amt);
	
	@Query("select p from PaymentDetailsEntity p where p.payment_date>=:lo_date and p.payment_date<=:up_date")
	Page<PaymentDetailsEntity> findPaymentsWithinDateRange(@Param("lo_date") LocalDate lo_date,
			@Param("up_date") LocalDate up_date, Pageable pageable);
	
	@Query("select SUM(p.amount) From PaymentDetailsEntity p Where p.reservation.room.room_number=:room_no")
	BigDecimal getAmountByRoomNumber(@Param("room_no") int room_no);
	
	@Query("select p from PaymentDetailsEntity p where p.reservation.room.room_number=:room_no")
	List<PaymentDetailsEntity> getPaymentByRoomNo(@Param("room_no") int room_no);
	
	@Query(value = "SELECT p.reservation.room.room_number, SUM(p.amount) FROM PaymentDetailsEntity p GROUP BY p.reservation.room.room_number",
			countQuery = "SELECT COUNT(DISTINCT p.reservation.room.room_number) FROM PaymentDetailsEntity p")
	Page<Object[]> getTotalAmountPerRoom(Pageable pageable);

	@Query("select sum(p.amount) from PaymentDetailsEntity p")
	BigDecimal getTotalRevenue();
	
	@Query("Select month(p.payment_date), sum(p.amount) from PaymentDetailsEntity p where year(p.payment_date) =:year group by month(p.payment_date) order by month(p.payment_date)")
	List<Object[]> getMonthlyRevenue(@Param("year") int year);
	
	@Modifying
	@Transactional
	@Query("UPDATE PaymentDetailsEntity p SET p.payment_status = :status WHERE p.payment_id = :id")
	int updatePaymentStatusByPaymentId(@Param("id") int id, @Param("status") String status);
	
	@Modifying
	@Transactional
	@Query("UPDATE PaymentDetailsEntity p SET p.payment_date = :date WHERE p.payment_id = :id")
	int updatePaymentDateByPaymentId(@Param("id") int id, @Param("date") LocalDate date);
	
	@Query("SELECT p FROM PaymentDetailsEntity p ORDER BY p.amount DESC LIMIT :n")
	List<PaymentDetailsEntity> findTopPayments(@Param("n") int n);
	
	@Query("SELECT new com.hotel.dto.PaymentGuestSpendingDto(p.reservation.guest_email, p.reservation.guest_name, SUM(p.amount)) " +
		       "FROM PaymentDetailsEntity p " +
		       "GROUP BY p.reservation.guest_email, p.reservation.guest_name " +
		       "HAVING SUM(p.amount) > :amount " +
		       "ORDER BY SUM(p.amount) DESC")
	List<PaymentGuestSpendingDto> findGuestsWhoSpentMoreThan(@Param("amount") BigDecimal amount);
		
	@Query("SELECT new com.hotel.dto.PaymentRoomTypeRevenueDto(p.reservation.room.roomType.type_name, SUM(p.amount)) " +
			       "FROM PaymentDetailsEntity p " +
			       "GROUP BY p.reservation.room.roomType.type_name " +
			       "ORDER BY SUM(p.amount) DESC")
		List<PaymentRoomTypeRevenueDto> findRevenueByRoomType();

	@Query("SELECT p FROM PaymentDetailsEntity p WHERE p.reservation.guest_email = :guest_email")
	Page<PaymentDetailsEntity> findPaymentHistoryByGuestEmail(@Param("guest_email") String guest_email,
			Pageable pageable);
}
