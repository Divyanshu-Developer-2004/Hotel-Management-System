package com.hotel.exceptions.roomamenity;

import lombok.AllArgsConstructor;
import lombok.Getter;

// When no amenities found for a specific room
@AllArgsConstructor
@Getter
public class NoAmenitiesFoundForRoomException extends RuntimeException {
	private String exceptionmsg;
}
