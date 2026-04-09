package com.hotel.exceptions.roomamenity;

import lombok.AllArgsConstructor;
import lombok.Getter;

// When the amenity list is completely empty in the system
@AllArgsConstructor
@Getter
public class NoRoomAmenitiesFoundException extends RuntimeException {
	private String exceptionmsg;
}
