package com.hotel.exceptions.roomtype;

import lombok.AllArgsConstructor;
import lombok.Getter;

// When a room type with the given ID does not exist
@AllArgsConstructor
@Getter
public class RoomTypeNotFoundException extends RuntimeException {
    private String exception_message;
}
