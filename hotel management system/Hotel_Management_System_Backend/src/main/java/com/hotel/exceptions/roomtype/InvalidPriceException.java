package com.hotel.exceptions.roomtype;

import lombok.AllArgsConstructor;
import lombok.Getter;

// When price per night is zero or negative
@AllArgsConstructor
@Getter
public class InvalidPriceException extends RuntimeException {
    private String exception_message;
}