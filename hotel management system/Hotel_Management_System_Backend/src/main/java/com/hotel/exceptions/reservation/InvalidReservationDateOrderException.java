package com.hotel.exceptions.reservation;

/**
 * Thrown when check-out date is before check-in date (or dates are inconsistent).
 */
public class InvalidReservationDateOrderException extends RuntimeException {

	public InvalidReservationDateOrderException() {
		super("Check-out date cannot be before check-in date.");
	}
}
