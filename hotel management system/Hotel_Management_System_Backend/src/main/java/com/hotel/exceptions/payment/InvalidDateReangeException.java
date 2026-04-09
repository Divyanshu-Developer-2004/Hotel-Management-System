package com.hotel.exceptions.payment;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class InvalidDateReangeException extends RuntimeException {
	private String exception_message;
}
