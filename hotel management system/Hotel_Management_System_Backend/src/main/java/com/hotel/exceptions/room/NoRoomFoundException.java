package com.hotel.exceptions.room;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

//When room list is empty
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class NoRoomFoundException extends RuntimeException{
	private String exceptionmsg;
}
