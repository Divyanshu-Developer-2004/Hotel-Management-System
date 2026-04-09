package com.hotel.exceptions.roomtype;

import lombok.AllArgsConstructor;
import lombok.Getter;

//When a room type with the same name already exists
@AllArgsConstructor
@Getter
public class DuplicateRoomTypeException extends RuntimeException{

	private String exception_message;
}
