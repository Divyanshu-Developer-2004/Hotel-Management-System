package com.hotel.exceptions.room;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class InvalidGuestCountException extends RuntimeException {
    private String exceptionmsg;
}
