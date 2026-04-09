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

import com.hotel.dao.AmenityDao;
import com.hotel.dto.AmenityDetails;
import com.hotel.dto.AmenityPageResponse;
import com.hotel.entity.AmenityDetailsEntity;
import com.hotel.exceptions.amenity.AmenityAlreadyExistsException;
import com.hotel.exceptions.amenity.NoAmenitiesFoundException;

@Service
public class AmenityService {
	
	@Autowired
	AmenityDao amenityDAO;
	
	@Autowired
	ModelMapper mapper;
	
	public ResponseEntity<?> getAllAmenityDetails(int page, int size) {
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize,
				JpaSort.unsafe(Sort.Direction.DESC, "amenity_id"));
		Page<AmenityDetailsEntity> amenities = amenityDAO.getAllAmenityDetails(pageable);

		if (amenities.getTotalElements() == 0) {
			throw new NoAmenitiesFoundException("No amenities found");
		}

		int totalPages = amenities.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize,
					JpaSort.unsafe(Sort.Direction.DESC, "amenity_id"));
			amenities = amenityDAO.getAllAmenityDetails(pageable);
		}

		List<AmenityDetails> dtos = amenities.getContent().stream()
				.map(amenity -> mapper.map(amenity, AmenityDetails.class))
				.collect(Collectors.toList());

		AmenityPageResponse body = new AmenityPageResponse(
				dtos,
				amenities.getNumber(),
				amenities.getSize(),
				amenities.getTotalPages(),
				amenities.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}
	
	public ResponseEntity<?> insertAmenities(AmenityDetails amenityDetails) {
	    List<AmenityDetailsEntity> existing = amenityDAO.findByName(amenityDetails.getName());

	    if (!existing.isEmpty()) {
	        throw new AmenityAlreadyExistsException("Amenity already exists, please enter new amenity");
	    }

	    AmenityDetailsEntity entity = mapper.map(amenityDetails, AmenityDetailsEntity.class);
	    amenityDAO.insertAmenityDetails(entity);
	    return ResponseEntity.ok("Amenity inserted successfully");
	}
	
	public ResponseEntity<?> getAmenitiesById(int id) {
	    Optional<AmenityDetailsEntity> amenity = amenityDAO.getAmenitiesById(id);
	    
	    if (amenity.isEmpty()) {
	        throw new NoAmenitiesFoundException("Amenity not found for id: " + id);
	    }
	    
	    AmenityDetails dto = mapper.map(amenity.get(), AmenityDetails.class);
	    return new ResponseEntity<>(dto, HttpStatus.FOUND);
	}
	
	public ResponseEntity<?> getAmenitiesByName(String name) {
		List<AmenityDetailsEntity> list = amenityDAO.findByName(name);
		if(list.isEmpty()) {
			throw new NoAmenitiesFoundException("No Amenities found by this name");
		}
        List<AmenityDetails> dtoList = list.stream()
                .map(entity -> mapper.map(entity, AmenityDetails.class))
                .collect(Collectors.toList());
        return new ResponseEntity<>(dtoList, HttpStatus.FOUND);
	}
	
}
