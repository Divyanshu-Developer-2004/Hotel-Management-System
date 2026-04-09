package com.hotel.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.JpaSort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hotel.dao.HotelDao;
import com.hotel.dto.HotelDetails;
import com.hotel.dto.HotelPageResponse;
import com.hotel.entity.HotelDetailsEntity;
import com.hotel.exceptions.hotelservice.DuplicateHotelException;
import com.hotel.exceptions.hotelservice.HotelNotFoundException;
import com.hotel.exceptions.hotelservice.HotelUpdateFailedException;
import com.hotel.exceptions.hotelservice.NoHotelsFoundException;

@Service
public class HotelService {
	@Autowired
	private ModelMapper mapper;

	@Autowired
	private HotelDao hotelDAO;
	public ResponseEntity<?> insertHotelDetails(HotelDetails hotelDetails) {
	    boolean exists = hotelDAO.existsByNameAndLocation(
	                        hotelDetails.getName(),
	                        hotelDetails.getLocation()
	                     );
	    if (exists) {
	        throw new DuplicateHotelException("Hotel already exists at this location: " 
	                                          + hotelDetails.getLocation());
	    }
	    HotelDetailsEntity entity = mapper.map(hotelDetails, HotelDetailsEntity.class);
	    hotelDAO.insertHotelDetails(entity);
	    return ResponseEntity.ok("Hotel inserted successfully");
	}
	public ResponseEntity<?> getAllHotelDetails(int page, int size) {
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize,
				JpaSort.unsafe(Sort.Direction.DESC, "hotel_id"));
		Page<HotelDetailsEntity> hotels = hotelDAO.getAllHotelDetails(pageable);

		if (hotels.getTotalElements() == 0) {
			throw new HotelNotFoundException("No hotels found");
		}

		int totalPages = hotels.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize,
					JpaSort.unsafe(Sort.Direction.DESC, "hotel_id"));
			hotels = hotelDAO.getAllHotelDetails(pageable);
		}

		List<HotelDetails> dtos = hotels.getContent().stream()
				.map(hotel -> mapper.map(hotel, HotelDetails.class))
				.collect(Collectors.toList());

		HotelPageResponse body = new HotelPageResponse(
				dtos,
				hotels.getNumber(),
				hotels.getSize(),
				hotels.getTotalPages(),
				hotels.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}
	public ResponseEntity<?> updateDescriptionByUsingId(String description, int id) {
	    long result = hotelDAO.updateDescriptionByUsingId(description, id);

	    if (result != 0) {
	        return new ResponseEntity<>("Updated Successfully", HttpStatus.ACCEPTED);
	    }
	    throw new HotelUpdateFailedException("Hotel not found with id: " + id);
	}


	public ResponseEntity<?> getHotelById(int id) {
	    Optional<HotelDetailsEntity> hotel = hotelDAO.getHotelById(id);

	    if (hotel.isPresent()) {
	        HotelDetails dto = mapper.map(hotel.get(), HotelDetails.class);
	        return new ResponseEntity<>(dto, HttpStatus.FOUND);
	    }
	    throw new NoHotelsFoundException("Hotel not found with id: " + id);
	}
	
	public ResponseEntity<?> getHotelByLocation(String location, int page, int size) {
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize,
				JpaSort.unsafe(Sort.Direction.DESC, "hotel_id"));
		Page<HotelDetailsEntity> hotels = hotelDAO.getHotelsByLocationPage(location, pageable);

		if (hotels.getTotalElements() == 0) {
			throw new NoHotelsFoundException("No Hotel Found");
		}

		int totalPages = hotels.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize,
					JpaSort.unsafe(Sort.Direction.DESC, "hotel_id"));
			hotels = hotelDAO.getHotelsByLocationPage(location, pageable);
		}

		List<HotelDetails> dtoList = hotels.getContent().stream()
				.map(entity -> mapper.map(entity, HotelDetails.class))
				.collect(Collectors.toList());

		HotelPageResponse body = new HotelPageResponse(
				dtoList,
				hotels.getNumber(),
				hotels.getSize(),
				hotels.getTotalPages(),
				hotels.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}

	// API 2: Search Hotel by Name
	public ResponseEntity<?> searchHotelsByName(String name, int page, int size) {
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize,
				JpaSort.unsafe(Sort.Direction.DESC, "hotel_id"));
		Page<HotelDetailsEntity> hotels = hotelDAO.searchHotelsByName(name, pageable);

		if (hotels.getTotalElements() == 0) {
			throw new NoHotelsFoundException("No hotels found matching name: " + name);
		}

		int totalPages = hotels.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize,
					JpaSort.unsafe(Sort.Direction.DESC, "hotel_id"));
			hotels = hotelDAO.searchHotelsByName(name, pageable);
		}

		List<HotelDetails> dtoList = hotels.getContent().stream()
				.map(entity -> mapper.map(entity, HotelDetails.class))
				.collect(Collectors.toList());

		HotelPageResponse body = new HotelPageResponse(
				dtoList,
				hotels.getNumber(),
				hotels.getSize(),
				hotels.getTotalPages(),
				hotels.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}

}
