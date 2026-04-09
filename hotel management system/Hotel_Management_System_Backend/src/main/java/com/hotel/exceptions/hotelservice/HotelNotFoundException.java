package com.hotel.exceptions.hotelservice;

import lombok.AllArgsConstructor;
import lombok.Getter;

// When hotel is not found by ID
@AllArgsConstructor
@Getter
public class HotelNotFoundException extends RuntimeException{
	private String exception_Message;

}
