package com.hotel.exceptions.reservation;

public class NoReservationsFoundException extends RuntimeException {
    public NoReservationsFoundException(String context) {
        super("No reservations found for " + context);
    }
}
