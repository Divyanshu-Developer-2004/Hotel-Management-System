package com.hotel.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hotel.dto.AmenityDetails;
import com.hotel.services.AmenityService;

@RestController
@RequestMapping("/api/amenities")
public class AmenityController {
	
	@Autowired
	AmenityService amenityService;
	
	@GetMapping("/getAllAmenities")
	public ResponseEntity<?> getAllAmenities(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return amenityService.getAllAmenityDetails(page, size);
	}
	
	@GetMapping("/getAmenitiesByID/{id}")
	public ResponseEntity<?> getAmenitiesByID(@PathVariable("id") int id) {
	    return amenityService.getAmenitiesById(id);
	}
	
	@PostMapping("/insertAmenities")
	public ResponseEntity<?> insertAmenities(@RequestBody AmenityDetails amenityDetails) {
	    return amenityService.insertAmenities(amenityDetails);
	}
	
	@GetMapping("/getAmenitiesByName/{name}")
	public ResponseEntity<?> getAmenitiesByName(@PathVariable("name") String name) {
		return amenityService.getAmenitiesByName(name);
	}
	
	
}
