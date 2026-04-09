package com.hotel.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ReservationGuestInfoDto {
	private String guest_name;
	private String guest_email;
	private String guest_phone;
	private LocalDate check_in_date;
	private LocalDate check_out_date;
	private int room_number;
	private String type_name;
}
