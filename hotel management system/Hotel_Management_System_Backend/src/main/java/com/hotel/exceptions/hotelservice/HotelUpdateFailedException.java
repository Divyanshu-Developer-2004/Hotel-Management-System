package com.hotel.exceptions.hotelservice;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class HotelUpdateFailedException extends RuntimeException{
	private String ex_message;
}
