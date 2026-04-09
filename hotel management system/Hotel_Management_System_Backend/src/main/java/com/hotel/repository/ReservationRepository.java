package com.hotel.repository;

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

import com.hotel.entity.ReservationDetailsEntity;
import com.hotel.entity.RoomTypeDetailsEntity;

public interface ReservationRepository extends JpaRepository<ReservationDetailsEntity, Integer> {

	@Query("select rde from ReservationDetailsEntity rde where rde.guest_email =:guest_email")
	Page<ReservationDetailsEntity> findByGuestEmail(@Param("guest_email") String guest_email, Pageable pageable);

	@Query("select rde from ReservationDetailsEntity rde join fetch rde.room where rde.room.room_id =:room_id")
	Page<ReservationDetailsEntity> findByRoomId(@Param("room_id") int room_id, Pageable pageable);
	
	
	@Modifying
	@Transactional
	@Query("UPDATE ReservationDetailsEntity rde SET rde.guest_phone = :phone WHERE rde.reservationId = :id")
	int updatePhoneById(@Param("id") int reservation_id, @Param("phone") String guest_phone);

	@Query("SELECT rde.check_out_date FROM ReservationDetailsEntity rde JOIN rde.room WHERE rde.check_out_date > :check_in_date AND rde.room.room_id = :roomId")
	List<LocalDate> findCheckOutDate(@Param("check_in_date") LocalDate check_in_date, @Param("roomId") int room_id);

	// Get reservation between the date range
	// any reservation that started before the range ended AND ended after the range
	// started
	@Query("SELECT r FROM ReservationDetailsEntity r WHERE r.check_in_date < :end AND r.check_out_date > :start")
	Page<ReservationDetailsEntity> findReservationsInDateRange(@Param("start") LocalDate start,
			@Param("end") LocalDate end, Pageable pageable);

	// Get reservation by check in date
	@Query("SELECT r FROM ReservationDetailsEntity r WHERE r.check_in_date = :checkInDate")
	Page<ReservationDetailsEntity> findReservationsByCheckInDate(@Param("checkInDate") LocalDate check_in_date, Pageable pageable);

	@Query("Select r from ReservationDetailsEntity r where r.guest_name=:guestName")
	Page<ReservationDetailsEntity> findReservationByName(@Param("guestName") String guestName, Pageable pageable);

	// Get upcoming reservation
	@Query("SELECT r FROM ReservationDetailsEntity r WHERE r.check_in_date > CURRENT_DATE")
	Page<ReservationDetailsEntity> findUpcomingReservations(Pageable pageable);

	@Modifying
	@Transactional
	@Query("UPDATE ReservationDetailsEntity r SET r.check_in_date = :checkIn WHERE r.reservationId = :id")
	int updateCheckInDate(@Param("id") int id, @Param("checkIn") LocalDate checkIn);

	@Modifying
	@Transactional
	@Query("UPDATE ReservationDetailsEntity r SET r.check_out_date = :checkOut WHERE r.reservationId = :id")
	int updateCheckOutDate(@Param("id") int id, @Param("checkOut") LocalDate checkOut);

	@Modifying
	@Transactional
	@Query("UPDATE ReservationDetailsEntity r SET r.check_in_date = :checkIn, r.check_out_date = :checkOut WHERE r.reservationId = :id")
	int updateBothDates(@Param("id") int id, @Param("checkIn") LocalDate checkIn, @Param("checkOut") LocalDate checkOut);
	
	@Query("SELECT r FROM ReservationDetailsEntity r WHERE r.check_in_date <= :today AND r.check_out_date >= :today")
	Page<ReservationDetailsEntity> getCurrentlyCheckedInGuests(@Param("today") LocalDate today, Pageable pageable);
	
	@Query("SELECT r FROM ReservationDetailsEntity r WHERE r.check_out_date = :today")
	Page<ReservationDetailsEntity> getReservationsExpiringToday(@Param("today") LocalDate today, Pageable pageable);
	
	@Query("SELECT r.room.roomType FROM ReservationDetailsEntity r WHERE r.reservationId = :reservationId")
	Optional<RoomTypeDetailsEntity> findRoomTypeByReservationId(@Param("reservationId") int reservationId);
}
