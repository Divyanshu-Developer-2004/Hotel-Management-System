package com.hotel.exceptions.hotelservice;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class NoHotelsFoundException extends RuntimeException{
	private String ex_message;

}
