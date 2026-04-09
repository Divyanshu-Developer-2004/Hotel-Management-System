package com.hotel.exceptions.reservation;

public class RoomNotFoundException extends RuntimeException {
    private final int roomId;

    public RoomNotFoundException(int roomId) {
        super("Room with ID " + roomId + " does not exist.");
        this.roomId = roomId;
    }

    public int getRoomId() { return roomId; }
}