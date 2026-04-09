package com.hotel.exceptions.amenity;

import lombok.AllArgsConstructor;
import lombok.Getter;

//When amenity list is empty in the system
@AllArgsConstructor
@Getter
public class NoAmenitiesFoundException extends RuntimeException{
private String exceptionmsg;
}
