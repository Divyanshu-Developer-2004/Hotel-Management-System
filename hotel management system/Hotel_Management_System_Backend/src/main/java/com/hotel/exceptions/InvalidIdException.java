package com.hotel.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class InvalidIdException extends RuntimeException{
	private String exception_message;
}
