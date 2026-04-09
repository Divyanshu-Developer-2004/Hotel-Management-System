package com.hotel.exceptions.review;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class NoReviewDataException extends RuntimeException {
	
	private String exception_message;
}
