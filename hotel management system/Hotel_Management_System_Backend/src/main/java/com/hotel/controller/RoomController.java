package com.hotel.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.dto.RoomDetails;
import com.hotel.dto.RoomPriceRangeDto;
import com.hotel.dto.RoomRequestDto;
import com.hotel.dto.RoomTypeInventoryDto;
import com.hotel.services.RoomService;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

	@Autowired
	private RoomService roomService;

	@GetMapping("/getAllRooms")
	public ResponseEntity<?> getAllRooms(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return roomService.getAllRoomDetails(page, size);
	}

	@GetMapping("/getRoomByID/{id}")
	public ResponseEntity<RoomDetails> getRoomByID(@PathVariable("id") int id) {
		return roomService.getRoomDetailsUsingId(id);
	}

	@GetMapping("/getAvaliableRooms")
	public ResponseEntity<?> getAvaliableRooms(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return roomService.getAllAvailableRooms(page, size);
	}

	@GetMapping("/getRoomsByRoomTypeID/{room_type_id}")
	public ResponseEntity<?> getRoomByRoomType(
			@PathVariable("room_type_id") int room_type_id,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return roomService.getRoomByRoomTypeId(room_type_id, page, size);
	}

	@PostMapping("/addNewRooms")
	public ResponseEntity<RoomDetails> addNewRooms(@RequestBody RoomRequestDto dto) {

		ResponseEntity<RoomDetails> savedRoom = roomService.addRoom(dto);
		return savedRoom;
	}

	@PutMapping("/updateAvailablity/{id}/{availibility_type}")
	public ResponseEntity<Integer> updateAvailablityOfRoom(@PathVariable("id") int id,
			@PathVariable("availibility_type") boolean type) {
		return roomService.updatedAvailibilityOfRoom(id, type);
	}

	@GetMapping("/available-by-type/{room_type_name}")
	public ResponseEntity<?> getAvailableRoomsByRoomTypeName(
			@PathVariable("room_type_name") String room_type_name,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return roomService.getAvailableRoomByRoomType(room_type_name, page, size);
	}

	@GetMapping("/price-range")
	public ResponseEntity<?> getRoomsBetweenThePriceRange(
			@RequestParam("min") BigDecimal minPrice,
			@RequestParam("max") BigDecimal maxPrice,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return roomService.getRoomInThePriceRange(minPrice, maxPrice, page, size);
	}
	
	@GetMapping("/available-count-by-type")
	public ResponseEntity<List<RoomTypeInventoryDto>> getAvailableRoomVsTotalRoomForEachRoomType(){
		List<RoomTypeInventoryDto> inventory = roomService.AvailableRoomVSTotalRoomOfSpecificRoomType();
		    return new ResponseEntity<>(inventory, HttpStatus.FOUND);   
	}
	
	@GetMapping("/capacity/{guests}")
	public ResponseEntity<?> getRoomsByCapacity(
			@PathVariable("guests") int guests,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
	    return roomService.roomsByCapacity(guests, page, size);
	}
	
	@GetMapping("/available-by-max-capacity")
	public ResponseEntity<?> getRoomsWithMaxCapacity(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size){
		return roomService.roomsByMaxCapacity(page, size);
	}
	
	
}
