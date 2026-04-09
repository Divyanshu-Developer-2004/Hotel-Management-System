package com.hotel.exceptions.room;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Getter
// When no rooms found for a given room type
public class NoRoomsForRoomTypeException extends RuntimeException {
	private String exception_message;
}
