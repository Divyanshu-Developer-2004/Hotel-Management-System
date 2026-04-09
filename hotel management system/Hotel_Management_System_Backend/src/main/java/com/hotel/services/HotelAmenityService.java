package com.hotel.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.JpaSort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hotel.dao.HotelAmenityDao;
import com.hotel.dto.HotelAmenityDetails;
import com.hotel.dto.HotelAmenityDetails2;
import com.hotel.dto.HotelAmenityPageResponse;
import com.hotel.dto.HotelsByAmenityPageResponse;
import com.hotel.entity.HotelAmenityDetailsEntity;
import com.hotel.exceptions.amenity.NoAmenitiesFoundException;
import com.hotel.exceptions.hotelservice.NoHotelsFoundException;

@Service
public class HotelAmenityService {
	 @Autowired
	 private HotelAmenityDao hotelAmenityDao;

	 private static HotelAmenityDetails toDto(HotelAmenityDetailsEntity entity) {
		 return new HotelAmenityDetails(
				 entity.getHotel().getName(),
				 entity.getHotel().getLocation(),
				 entity.getId().getAmenity_id(),
				 entity.getAmenity().getName(),
				 entity.getAmenity().getDescription());
	 }

	 private static HotelAmenityDetails2 toDto2(HotelAmenityDetailsEntity entity) {
		 HotelAmenityDetails2 dto = new HotelAmenityDetails2();
		 dto.setName(entity.getHotel().getName());
		 dto.setLocation(entity.getHotel().getLocation());
		 dto.setAmenity_id(entity.getId().getAmenity_id());
		 return dto;
	 }
	 
	  @Transactional(readOnly = true)
	  public ResponseEntity<?> getAmenitiesByHotelId(int hotelId, int page, int size) {
		  int safePage = Math.max(0, page);
		  int safeSize = Math.min(Math.max(size, 1), 100);
		  Pageable pageable = PageRequest.of(safePage, safeSize,
				  JpaSort.unsafe(Sort.Direction.DESC, "amenity_id"));
		  Page<HotelAmenityDetailsEntity> p = hotelAmenityDao.getAmenitiesByHotelIdPage(hotelId, pageable);

		  if (p.getTotalElements() == 0) {
			  throw new NoHotelsFoundException("No hotel found for id: " + hotelId);
		  }

		  int totalPages = p.getTotalPages();
		  if (safePage >= totalPages) {
			  int lastPage = Math.max(0, totalPages - 1);
			  pageable = PageRequest.of(lastPage, safeSize,
					  JpaSort.unsafe(Sort.Direction.DESC, "amenity_id"));
			  p = hotelAmenityDao.getAmenitiesByHotelIdPage(hotelId, pageable);
		  }

		  List<HotelAmenityDetails> result = p.getContent().stream()
				  .map(HotelAmenityService::toDto)
				  .collect(Collectors.toList());

		  HotelAmenityPageResponse body = new HotelAmenityPageResponse(
				  result,
				  p.getNumber(),
				  p.getSize(),
				  p.getTotalPages(),
				  p.getTotalElements());
		  return new ResponseEntity<>(body, HttpStatus.FOUND);
	    }
	  
	  
	  @Transactional(readOnly = true)
	  public ResponseEntity<?> getHotelsByAmenityId(int amenityId, int page, int size) {
		  int safePage = Math.max(0, page);
		  int safeSize = Math.min(Math.max(size, 1), 100);
		  Pageable pageable = PageRequest.of(safePage, safeSize,
				  JpaSort.unsafe(Sort.Direction.DESC, "hotel_id"));
		  Page<HotelAmenityDetailsEntity> p = hotelAmenityDao.getHotelsByAmenityIdPage(amenityId, pageable);

		  if (p.getTotalElements() == 0) {
			  throw new NoAmenitiesFoundException("No Amenity id found");
		  }

		  int totalPages = p.getTotalPages();
		  if (safePage >= totalPages) {
			  int lastPage = Math.max(0, totalPages - 1);
			  pageable = PageRequest.of(lastPage, safeSize,
					  JpaSort.unsafe(Sort.Direction.DESC, "hotel_id"));
			  p = hotelAmenityDao.getHotelsByAmenityIdPage(amenityId, pageable);
		  }

		  List<HotelAmenityDetails2> result = p.getContent().stream()
				  .map(HotelAmenityService::toDto2)
				  .collect(Collectors.toList());

		  HotelsByAmenityPageResponse body = new HotelsByAmenityPageResponse(
				  result,
				  p.getNumber(),
				  p.getSize(),
				  p.getTotalPages(),
				  p.getTotalElements());
		  return new ResponseEntity<>(body, HttpStatus.FOUND);
	  }

	
	

}
