package com.hotel.exceptions.reservation;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class NoUpcomingReservationsFoundException extends RuntimeException {
	private String exceptionmsg;
}
