package com.hotel.exceptions.payment;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class InvalidInputException extends RuntimeException {
	private String string;
}
