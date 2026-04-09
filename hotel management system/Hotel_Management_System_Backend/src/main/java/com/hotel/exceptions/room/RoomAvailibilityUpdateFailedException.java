package com.hotel.exceptions.room;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

// When availability update affects no rows
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class RoomAvailibilityUpdateFailedException extends RuntimeException {
	private String exceptionmsg;
}
