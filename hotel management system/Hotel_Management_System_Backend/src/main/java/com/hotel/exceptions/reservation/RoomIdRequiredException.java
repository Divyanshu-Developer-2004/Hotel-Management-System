package com.hotel.exceptions.reservation;

public class RoomIdRequiredException extends RuntimeException {
	public RoomIdRequiredException() {
		super("room_id is required to make a reservation.");
	}
}