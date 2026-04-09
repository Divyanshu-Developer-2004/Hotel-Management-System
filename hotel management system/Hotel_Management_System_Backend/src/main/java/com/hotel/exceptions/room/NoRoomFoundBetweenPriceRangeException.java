package com.hotel.exceptions.room;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class NoRoomFoundBetweenPriceRangeException extends RuntimeException{
	private String exceptionmsg;
}
