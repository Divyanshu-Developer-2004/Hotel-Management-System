package com.hotel.exceptions.room;

import lombok.AllArgsConstructor;
import lombok.Getter;

// When room number is duplicate
@AllArgsConstructor
@Getter
public class DuplicateRoomNumberException extends RuntimeException {
	private String exceptionmsg;
}
