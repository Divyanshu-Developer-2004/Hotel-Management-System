package com.hotel.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.dto.HotelDetails;
import com.hotel.services.HotelAmenityService;
import com.hotel.services.HotelService;


@CrossOrigin(origins = "http://localhost:8085")
@RestController
@RequestMapping("/api/hotels")
public class HotelController {
	
	@Autowired
	HotelService hotelService;
	
	@Autowired
    private HotelAmenityService hotelAmenityService;
	
	@GetMapping("/getAllHotels")
	public ResponseEntity<?> getAllHotels(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return hotelService.getAllHotelDetails(page, size);
	}
	
	@GetMapping("/getHotelsByID/{id}")
	public ResponseEntity<?> getHotelByID(@PathVariable("id") int id) {
	    return hotelService.getHotelById(id);
	}
	@PostMapping("/insertHotels")
	public ResponseEntity<?> insertHotel(@RequestBody HotelDetails hotelDetails) {
	    return hotelService.insertHotelDetails(hotelDetails);
	}
	
	@PutMapping("/updateHotel/{id}")
	public ResponseEntity<?> updateHotelByID(@RequestParam String description, @PathVariable("id") int id) {
	    return hotelService.updateDescriptionByUsingId(description, id);
	}
	
	@DeleteMapping("/deleteHotelByID/{id}")
	public void deleteHotelByID(@PathVariable("id") int id) {
		
	}
	
	@GetMapping("/getHotel/{id}/amenities")
	public ResponseEntity<?> getAmenitiesOfHotelByID(
			@PathVariable("id") int id,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return hotelAmenityService.getAmenitiesByHotelId(id, page, size);
	}
	
	@GetMapping("/getHotelByLocation/{location}/")
	public ResponseEntity<?> getHotelByUsingLocation(
			@PathVariable("location") String location,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return hotelService.getHotelByLocation(location, page, size);
	}
	
	@GetMapping("/getAmenityByHotelId/{id}")
	public ResponseEntity<?> getHotelsByUsingAmenity(
			@PathVariable("id") int id,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return hotelAmenityService.getHotelsByAmenityId(id, page, size);
	}
	
	@GetMapping("/searchByName")
	public ResponseEntity<?> searchHotelsByName(
			@RequestParam("name") String name,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return hotelService.searchHotelsByName(name, page, size);
	}
}
