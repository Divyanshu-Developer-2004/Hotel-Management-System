package com.hotel.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReservationDto {

	private Integer reservation_id;

	private String guest_name;

	private String guest_email;

	private String guest_phone;

	private LocalDate check_in_date;

	private LocalDate check_out_date;

	private Integer room_id;
}
