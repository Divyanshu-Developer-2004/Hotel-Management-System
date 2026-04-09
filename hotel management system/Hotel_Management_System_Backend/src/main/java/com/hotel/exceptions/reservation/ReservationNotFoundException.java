package com.hotel.exceptions.reservation;

public class ReservationNotFoundException extends RuntimeException {
    private final int reservationId;

    public ReservationNotFoundException(int reservationId) {
        super("Reservation with ID " + reservationId + " not found.");
        this.reservationId = reservationId;
    }

    public int getReservationId() { return reservationId; }
}