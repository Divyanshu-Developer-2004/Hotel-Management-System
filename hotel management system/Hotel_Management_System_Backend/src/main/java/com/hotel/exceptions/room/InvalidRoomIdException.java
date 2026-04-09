package com.hotel.exceptions.room;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
//When a room ID is invalid (<=0)
public class InvalidRoomIdException extends RuntimeException{
	private String exceptionmsg;
}
