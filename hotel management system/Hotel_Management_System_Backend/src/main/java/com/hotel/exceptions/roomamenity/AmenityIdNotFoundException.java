package com.hotel.exceptions.roomamenity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class AmenityIdNotFoundException extends RuntimeException {
	private String exceptionmsg;
}
