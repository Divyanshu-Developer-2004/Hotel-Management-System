package com.hotel.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.services.RoomAmenityService;

@RestController
@RequestMapping("/api/roomamenities")
public class RoomAmenityController {

	@Autowired
	RoomAmenityService roomAmenityService;

	@GetMapping("/getAllRoomAmenities")
	public ResponseEntity<?> getAllRoomAmenities(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return roomAmenityService.getAllRoomAmenities(page, size);
	}

	// Give a room ID, get back all amenities of that room
	@GetMapping("/getAmenitiesByRoomId/{room_id}")
	public ResponseEntity<?> getAmenitiesByRoomId(
			@PathVariable("room_id") int roomId,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return roomAmenityService.getAmenitiesByRoomId(roomId, page, size);
	}

	// get rooms with specific amenity id
	@GetMapping("/rooms-with-amenity/{amenity_id}")
	public ResponseEntity<?> getRoomsWithSpecificAmenity(
			@PathVariable("amenity_id") int amenity_id,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return roomAmenityService.getRoomUsingAmenityId(amenity_id, page, size);
	}

	// get rooms with amenity count
	@GetMapping("/rooms-amenity-count")
	public ResponseEntity<?> getRoomsWithAmenityCount(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return roomAmenityService.getRoomsWithAmenityCount(page, size);
	}
}