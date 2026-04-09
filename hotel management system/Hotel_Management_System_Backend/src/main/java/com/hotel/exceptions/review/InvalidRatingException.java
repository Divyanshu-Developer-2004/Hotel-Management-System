package com.hotel.exceptions.review;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class InvalidRatingException extends RuntimeException {
	private String exception_message;
}
