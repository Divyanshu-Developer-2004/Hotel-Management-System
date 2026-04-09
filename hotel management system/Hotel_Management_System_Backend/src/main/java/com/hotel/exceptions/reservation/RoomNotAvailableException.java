package com.hotel.exceptions.reservation;


public class RoomNotAvailableException extends RuntimeException {
    private final int roomId;

    public RoomNotAvailableException(int roomId) {
        super("Room with ID " + roomId + " is not available for reservation.");
        this.roomId = roomId;
    }

    public int getRoomId() { return roomId; }
}
