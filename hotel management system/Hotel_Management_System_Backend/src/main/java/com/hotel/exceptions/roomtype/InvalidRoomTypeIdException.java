package com.hotel.exceptions.roomtype;

import lombok.AllArgsConstructor;
import lombok.Getter;

// When the provided room type ID is invalid (zero or negative)
@AllArgsConstructor
@Getter
public class InvalidRoomTypeIdException extends RuntimeException {
    private String exception_message;
}
