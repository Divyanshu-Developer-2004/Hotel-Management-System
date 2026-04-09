package com.hotel.exceptions.amenity;

import lombok.AllArgsConstructor;
import lombok.Getter;

// When amenity is not found by ID
@AllArgsConstructor
@Getter
public class AmenityAlreadyExistsException extends RuntimeException{
private String exceptionmsg;
}
