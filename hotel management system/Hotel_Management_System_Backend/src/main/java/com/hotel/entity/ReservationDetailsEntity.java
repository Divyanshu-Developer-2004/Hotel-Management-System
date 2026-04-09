package com.hotel.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "reservation")
@AllArgsConstructor
@NoArgsConstructor
public class ReservationDetailsEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "reservation_id")
	private int reservationId;

	@Column(nullable = false)
	private String guest_name;

	@Column(nullable = false)
	private String guest_email;

	@Column(nullable = false)
	private String guest_phone;

	@Column(nullable = false)
	private LocalDate check_in_date;

	@Column(nullable = false)
	private LocalDate check_out_date;

	@ManyToOne
	@JoinColumn(name = "room_id")
	private RoomDetailsEntity room;

}