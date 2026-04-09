package com.hotel.exceptions.roomtype;

import lombok.AllArgsConstructor;
import lombok.Getter;

// When max occupancy is zero or negative
@AllArgsConstructor
@Getter
public class InvalidOccupancyException extends RuntimeException {
    private String exception_message;
}