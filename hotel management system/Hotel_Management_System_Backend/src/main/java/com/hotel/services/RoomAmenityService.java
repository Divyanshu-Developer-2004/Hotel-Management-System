package com.hotel.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.hotel.dao.RoomAmenityDao;
import com.hotel.dto.RoomAmenityCountDto;
import com.hotel.dto.RoomAmenityCountPageResponse;
import com.hotel.dto.RoomAmenityDto;
import com.hotel.dto.RoomAmenityPageResponse;
import com.hotel.dto.RoomWithAmenityDto;
import com.hotel.entity.AmenityDetailsEntity;
import com.hotel.entity.RoomAmenityDetails;
import com.hotel.exceptions.ResourceNotFoundException;
import com.hotel.exceptions.room.InvalidRoomIdException;
import com.hotel.exceptions.roomamenity.AmenityIdNotFoundException;
import com.hotel.exceptions.roomamenity.NoAmenitiesFoundForRoomException;
import com.hotel.exceptions.roomamenity.NoRoomAmenitiesFoundException;
import com.hotel.exceptions.roomamenity.NoRoomsFoundForAmenityException;

@Service
public class RoomAmenityService {

	@Autowired
	RoomAmenityDao roomAmenityDao;
	@Autowired
	ModelMapper modelMapper;

	private RoomAmenityDto mapToDto(RoomAmenityDetails ra) {
		RoomAmenityDto dto = new RoomAmenityDto();
		dto.setRoomNumber(ra.getRoom().getRoom_number());
		dto.setAmenityName(ra.getAmenity().getName());
		dto.setAmenityDescription(ra.getAmenity().getDescription());
		return dto;
	}

	public ResponseEntity<?> getAmenitiesByRoomId(int roomId, int page, int size) {
		if (roomId <= 0) {
			throw new InvalidRoomIdException("Your given room id: " + roomId + " is invalid.");
		}
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize);
		Page<RoomAmenityDetails> amenities = roomAmenityDao.getAmenitiesByRoomId(roomId, pageable);

		if (amenities.getTotalElements() == 0) {
			throw new NoAmenitiesFoundForRoomException("No amenities found for room id: " + roomId);
		}

		int totalPages = amenities.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize);
			amenities = roomAmenityDao.getAmenitiesByRoomId(roomId, pageable);
		}

		List<RoomAmenityDto> result = amenities.getContent().stream()
				.map(this::mapToDto).collect(Collectors.toList());

		RoomAmenityPageResponse body = new RoomAmenityPageResponse(
				result,
				amenities.getNumber(),
				amenities.getSize(),
				amenities.getTotalPages(),
				amenities.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}

	public ResponseEntity<?> getAllRoomAmenities(int page, int size) {
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize);
		Page<RoomAmenityDetails> amenities = roomAmenityDao.getAllRoomAmenities(pageable);

		if (amenities.getTotalElements() == 0) {
			throw new NoRoomAmenitiesFoundException("No room amenities found in the system.");
		}

		int totalPages = amenities.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize);
			amenities = roomAmenityDao.getAllRoomAmenities(pageable);
		}

		List<RoomAmenityDto> result = amenities.getContent().stream()
				.map(this::mapToDto).collect(Collectors.toList());

		RoomAmenityPageResponse body = new RoomAmenityPageResponse(
				result,
				amenities.getNumber(),
				amenities.getSize(),
				amenities.getTotalPages(),
				amenities.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}

	// Get room which has specific amenity id
	public ResponseEntity<?> getRoomUsingAmenityId(int amenityId, int page, int size) {

		Optional<AmenityDetailsEntity> finding_amenityId = roomAmenityDao.getAmenityById(amenityId);
		if (finding_amenityId.isEmpty()) {
			throw new AmenityIdNotFoundException("Amenity id: " + amenityId + " not found");
		}

		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize);
		Page<RoomAmenityDetails> roomsWithSpecificAmenityId = roomAmenityDao.getRoomUsingSpecificAmenityId(amenityId,
				pageable);

		if (roomsWithSpecificAmenityId.getTotalElements() == 0) {
			throw new NoRoomsFoundForAmenityException("No rooms found for amenity id: " + amenityId);
		}

		int totalPages = roomsWithSpecificAmenityId.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize);
			roomsWithSpecificAmenityId = roomAmenityDao.getRoomUsingSpecificAmenityId(amenityId, pageable);
		}

		List<RoomWithAmenityDto> result = roomsWithSpecificAmenityId.getContent().stream().map(rooms -> {
			RoomWithAmenityDto dto = new RoomWithAmenityDto();
			dto.setAmenityName(rooms.getAmenity().getName());
			dto.setPrice_per_night(rooms.getRoom().getRoomType().getPrice_per_night());
			dto.setRoom_number(rooms.getRoom().getRoom_number());
			dto.setType_name(rooms.getRoom().getRoomType().getType_name());

			return dto;
		}).toList();
		return new ResponseEntity<>(result, HttpStatus.FOUND);
	}

	// getting each room with Amenity count of each
	public ResponseEntity<?> getRoomsWithAmenityCount(int page, int size) {
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize);
		Page<Object[]> pagedResult = roomAmenityDao.findRoomsWithAmenityCountOfEach(pageable);

		if (pagedResult.getTotalElements() == 0) {
			throw new ResourceNotFoundException("No rooms with amenity data found");
		}

		int totalPages = pagedResult.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize);
			pagedResult = roomAmenityDao.findRoomsWithAmenityCountOfEach(pageable);
		}

		List<RoomAmenityCountDto> result = pagedResult.getContent().stream().map(rooms -> {
			RoomAmenityCountDto dto = new RoomAmenityCountDto();
			// Number Avoids ClassCastException — JPA may return Integer or Long
			// When a JPQL query returns Object[], JPA decides the actual type at runtime
			// based on the database driver and the SQL function used.
			dto.setRoomNumber(((Number) rooms[0]).intValue());
			dto.setTypeName((String) rooms[1]);
			dto.setAmenityCount(((Number) rooms[2]).longValue());
			return dto;
		}).toList();

		RoomAmenityCountPageResponse body = new RoomAmenityCountPageResponse(
				result,
				pagedResult.getNumber(),
				pagedResult.getSize(),
				pagedResult.getTotalPages(),
				pagedResult.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}
}