package com.hotel.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class IdNotFoundInDbException extends RuntimeException{
	private String exception_message;
}
