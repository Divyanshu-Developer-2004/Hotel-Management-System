package com.hotel.exceptions.roomamenity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class NoRoomsFoundForAmenityException extends RuntimeException {
	private String exceptionmsg;
}
