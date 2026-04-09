package com.hotel.exceptions.reservation;

public class InvalidPhoneNumberException extends RuntimeException {
    public InvalidPhoneNumberException() {
        super("Invalid phone number check either 10 digit, not empty and not null");
    }
}
