package com.hotel.exceptions.roomtype;

import lombok.AllArgsConstructor;
import lombok.Getter;

// When no room types exist in the database
@AllArgsConstructor
@Getter
public class NoRoomTypesFoundException extends RuntimeException {
    private String exception_message;
}