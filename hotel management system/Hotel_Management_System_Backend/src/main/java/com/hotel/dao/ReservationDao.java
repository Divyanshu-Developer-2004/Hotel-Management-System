package com.hotel.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.hotel.entity.ReservationDetailsEntity;
import com.hotel.entity.RoomTypeDetailsEntity;
import com.hotel.repository.ReservationRepository;

@Repository
public class ReservationDao {
	@Autowired
	private ReservationRepository reservationRepository;

	public Page<ReservationDetailsEntity> getAllReservations(Pageable pageable) {
		return reservationRepository.findAll(pageable);
	}

	public Optional<ReservationDetailsEntity> getReservationById(int id) {
		return reservationRepository.findById(id);
	}

	public Page<ReservationDetailsEntity> getByGuestEmail(String email, Pageable pageable) {
		return reservationRepository.findByGuestEmail(email, pageable);
	}

	public Page<ReservationDetailsEntity> getByRoomId(int room_id, Pageable pageable) {
		return reservationRepository.findByRoomId(room_id, pageable);
	}

	public ReservationDetailsEntity saveReservation(ReservationDetailsEntity reservationDetailsEntity) {
		ReservationDetailsEntity reservation = reservationRepository.save(reservationDetailsEntity);
		return reservation;
	}

	public int updatePhoneById(int id, String phone) {
		return reservationRepository.updatePhoneById(id, phone);
	}
	

	public List<LocalDate> getCheckOutDate(LocalDate check_in_date,int room_id) {
		return reservationRepository.findCheckOutDate(check_in_date,room_id);
	}
	
	//Sombit started from here
	
	public Page<ReservationDetailsEntity> getReservationsInDateRange(LocalDate start_date, LocalDate end_date, Pageable pageable){
		return reservationRepository.findReservationsInDateRange(start_date, end_date, pageable);
	}
	
	public Page<ReservationDetailsEntity> findReservationsUsingCheckInDate(LocalDate check_in_date, Pageable pageable){
		return reservationRepository.findReservationsByCheckInDate(check_in_date, pageable);
	}
	
	public Page<ReservationDetailsEntity> findReservationsByGuestName(String guest_name, Pageable pageable){
		return reservationRepository.findReservationByName(guest_name, pageable);
	}
	
	public Page<ReservationDetailsEntity> findTheUpcomingReservations(Pageable pageable){
		return reservationRepository.findUpcomingReservations(pageable);
	}
	
	public int updateCheckInDate(int id, LocalDate checkInDate) {
        return reservationRepository.updateCheckInDate(id, checkInDate);
    }

    public int updateCheckOutDate(int id, LocalDate checkOutDate) {
        return reservationRepository.updateCheckOutDate(id, checkOutDate);
    }

    public int updateBothDates(int id, LocalDate checkInDate, LocalDate checkOutDate) {
        return reservationRepository.updateBothDates(id, checkInDate, checkOutDate);
    }
    
    public Page<ReservationDetailsEntity> getCurrentlyCheckedInGuests(Pageable pageable) {
        return reservationRepository.getCurrentlyCheckedInGuests(LocalDate.now(), pageable);
    }
    
    public Page<ReservationDetailsEntity> getReservationsExpiringToday(Pageable pageable) {
        return reservationRepository.getReservationsExpiringToday(LocalDate.now(), pageable);
    }
  
    public Optional<RoomTypeDetailsEntity> getRoomTypeByReservationId(int reservationId) {
        return reservationRepository.findRoomTypeByReservationId(reservationId);
    }
}
