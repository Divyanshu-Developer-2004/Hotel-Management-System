package com.hotel.exceptions.room;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
// When no available rooms exist
public class NoAvailableRoomsException extends RuntimeException{

	private String exceptionmsg;
}
