package com.hotel.exceptions.hotelservice;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class DuplicateHotelException extends RuntimeException{
	private String ex_message;

}
