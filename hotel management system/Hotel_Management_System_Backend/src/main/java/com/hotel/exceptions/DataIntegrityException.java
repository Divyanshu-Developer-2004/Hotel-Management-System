package com.hotel.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class DataIntegrityException extends RuntimeException {
	private String exceptionmsg;
}
