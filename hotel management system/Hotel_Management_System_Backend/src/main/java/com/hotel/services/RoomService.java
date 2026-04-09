package com.hotel.services;

import java.math.BigDecimal;
import java.util.List;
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

import com.hotel.dao.RoomDao;
import com.hotel.dao.RoomTypeDao;
import com.hotel.entity.RoomDetailsEntity;
import com.hotel.dto.RoomDetails;
import com.hotel.dto.RoomPageResponse;
import com.hotel.dto.RoomPriceRangeDto;
import com.hotel.dto.RoomPriceRangePageResponse;
import com.hotel.dto.RoomRequestDto;
import com.hotel.dto.RoomTypeInventoryDto;
import com.hotel.entity.RoomTypeDetailsEntity;
import com.hotel.exceptions.DataIntegrityException;
import com.hotel.exceptions.ResourceNotFoundException;
import com.hotel.exceptions.room.DuplicateRoomNumberException;
import com.hotel.exceptions.room.InvalidGuestCountException;
import com.hotel.exceptions.room.InvalidPriceRangeException;
import com.hotel.exceptions.room.InvalidRoomDataException;
import com.hotel.exceptions.room.InvalidRoomIdException;
import com.hotel.exceptions.room.NoAvailableRoomsException;
import com.hotel.exceptions.room.NoRoomFoundBetweenPriceRangeException;
import com.hotel.exceptions.room.NoRoomFoundException;
import com.hotel.exceptions.room.NoRoomsForRoomTypeException;
import com.hotel.exceptions.roomtype.InvalidRoomTypeIdException;
import com.hotel.exceptions.roomtype.RoomTypeNotFoundException;
import com.hotel.exceptions.room.RoomAvailibilityUpdateFailedException;

import org.springframework.transaction.annotation.Transactional;

@Service
public class RoomService {

	@Autowired
	private RoomDao roomDao;

	@Autowired
	private ModelMapper modelMapper;

	@Autowired
	private RoomTypeDao roomTypeDao;

	public ResponseEntity<?> getAllRoomDetails(int page, int size) {
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize,
				JpaSort.unsafe(Sort.Direction.DESC, "room_id"));
		Page<RoomDetailsEntity> rooms = roomDao.getAllRoomsPage(pageable);

		if (rooms.getTotalElements() == 0) {
			throw new NoRoomFoundException("No Room Found");
		}

		int totalPages = rooms.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize,
					JpaSort.unsafe(Sort.Direction.DESC, "room_id"));
			rooms = roomDao.getAllRoomsPage(pageable);
		}

		List<RoomDetails> roomDetails = rooms.getContent().stream()
				.map(room -> modelMapper.map(room, RoomDetails.class))
				.collect(Collectors.toList());

		RoomPageResponse body = new RoomPageResponse(
				roomDetails,
				rooms.getNumber(),
				rooms.getSize(),
				rooms.getTotalPages(),
				rooms.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}

	public ResponseEntity<RoomDetails> getRoomDetailsUsingId(int id) {
		if (id <= 0) {
			throw new InvalidRoomIdException("Your given id: " + id + " is invalid.");
		}
		RoomDetailsEntity room = roomDao.getRoomDetailsById(id);
		if (room == null) {
			throw new NoRoomFoundException("No Room found on your given id: " + id);
		}

		RoomDetails roomDetails = modelMapper.map(room, RoomDetails.class);
		return new ResponseEntity<>(roomDetails, HttpStatus.FOUND);
	}

	public ResponseEntity<?> getAllAvailableRooms(int page, int size) {
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize,
				JpaSort.unsafe(Sort.Direction.DESC, "room_id"));
		Page<RoomDetailsEntity> rooms = roomDao.getAvailableRoomsPage(pageable);

		if (rooms.getTotalElements() == 0) {
			throw new NoAvailableRoomsException("No Rooms Available.");
		}

		int totalPages = rooms.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize,
					JpaSort.unsafe(Sort.Direction.DESC, "room_id"));
			rooms = roomDao.getAvailableRoomsPage(pageable);
		}

		List<RoomDetails> roomDetails = rooms.getContent().stream()
				.map(room -> modelMapper.map(room, RoomDetails.class))
				.collect(Collectors.toList());

		RoomPageResponse body = new RoomPageResponse(
				roomDetails,
				rooms.getNumber(),
				rooms.getSize(),
				rooms.getTotalPages(),
				rooms.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}

	public ResponseEntity<?> getRoomByRoomTypeId(int id, int page, int size) {
		if (id <= 0) {
			throw new InvalidRoomTypeIdException("Your given id: " + id + " is invalid.");
		}
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize,
				JpaSort.unsafe(Sort.Direction.DESC, "room_id"));
		Page<RoomDetailsEntity> rooms = roomDao.getRoomTypesByIdPage(id, pageable);

		if (rooms.getTotalElements() == 0) {
			throw new NoRoomsForRoomTypeException("No room found based on your id: " + id);
		}

		int totalPages = rooms.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize,
					JpaSort.unsafe(Sort.Direction.DESC, "room_id"));
			rooms = roomDao.getRoomTypesByIdPage(id, pageable);
		}

		List<RoomDetails> roomDetails = rooms.getContent().stream()
				.map(room -> modelMapper.map(room, RoomDetails.class))
				.collect(Collectors.toList());

		RoomPageResponse body = new RoomPageResponse(
				roomDetails,
				rooms.getNumber(),
				rooms.getSize(),
				rooms.getTotalPages(),
				rooms.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}

	@Transactional
	public ResponseEntity<Integer> updatedAvailibilityOfRoom(int id, boolean availability_type) {
		if (id <= 0) {
			throw new InvalidRoomIdException("Your given id: " + id + " is invalid.");
		}
		int rowsUpdated = roomDao.updateRoomAvailibility(id, availability_type);
		if (rowsUpdated == 0) {
			throw new RoomAvailibilityUpdateFailedException("Room id: " + id + " is not available.");
		}
		return new ResponseEntity<>(rowsUpdated, HttpStatus.ACCEPTED);
	}

	public ResponseEntity<RoomDetails> addRoom(RoomRequestDto dto) {
		if (dto == null) {
			throw new InvalidRoomDataException("Room data cannot be null.");
		}
		if (dto.getRoom_number() <= 0) {
			throw new InvalidRoomDataException("Room number must be a positive integer.");
		}
		if (dto.getRoomTypeId() <= 0) {
			throw new InvalidRoomTypeIdException("Your gived room type id: " + dto.getRoomTypeId() + " is invalid. ");
		}

		// Check if room number already exists
		List<RoomDetailsEntity> existingRooms = roomDao.getAllRooms();
		boolean isDuplicate = existingRooms.stream().anyMatch(room -> room.getRoom_number() == dto.getRoom_number());
		if (isDuplicate) {
			throw new DuplicateRoomNumberException("Room with number " + dto.getRoom_number() + " already exists.");
		}

		RoomTypeDetailsEntity roomType = roomDao.findRoomTypeById(dto.getRoomTypeId());
		if (roomType == null) {
			throw new RoomTypeNotFoundException("Room type " + dto.getRoomTypeId() + " not found. ");
		}

		RoomDetailsEntity room = modelMapper.map(dto, RoomDetailsEntity.class);
		room.setRoomType(roomType);

		RoomDetailsEntity savedRoom = roomDao.saveRoom(room);

		RoomDetails roomDetails_add = modelMapper.map(savedRoom, RoomDetails.class);
		return new ResponseEntity<>(roomDetails_add, HttpStatus.OK);
	}

	// Getting available rooms using the specific room type
	public ResponseEntity<?> getAvailableRoomByRoomType(String room_type, int page, int size) {
		if (roomTypeDao.getRoomTypeUsingRoomTypeName(room_type, Pageable.unpaged()).isEmpty()) {
			throw new RoomTypeNotFoundException(room_type + " not found.");
		}
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize,
				JpaSort.unsafe(Sort.Direction.DESC, "room_id"));
		Page<RoomDetailsEntity> rooms = roomDao.findAvailableRoomByUsingRoomTypePage(room_type, pageable);

		int totalPages = rooms.getTotalPages();
		if (safePage >= totalPages && totalPages > 0) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize,
					JpaSort.unsafe(Sort.Direction.DESC, "room_id"));
			rooms = roomDao.findAvailableRoomByUsingRoomTypePage(room_type, pageable);
		}

		List<RoomDetails> available_rooms = rooms.getContent().stream()
				.map(rooms2 -> modelMapper.map(rooms2, RoomDetails.class)).collect(Collectors.toList());

		RoomPageResponse body = new RoomPageResponse(
				available_rooms,
				rooms.getNumber(),
				rooms.getSize(),
				rooms.getTotalPages(),
				rooms.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}

	// Getting rooms in between the price range
	public ResponseEntity<?> getRoomInThePriceRange(BigDecimal min_price, BigDecimal max_price, int page, int size) {
		// Checking if min is greater than max
		if (min_price != null && max_price != null && min_price.compareTo(max_price) > 0) {
			throw new InvalidPriceRangeException(
					"Minimum price (" + min_price + ") cannot be greater than maximum price (" + max_price + ")");
		}
		// Check if rooms exist in that range
		if (roomTypeDao.getRoomTypeInPriceRange(min_price, max_price, Pageable.unpaged()).isEmpty()) {
			throw new NoRoomFoundBetweenPriceRangeException(
					"No room available between " + min_price + " and " + max_price);
		}

		// List<RoomPriceRangeDto>
		// room=roomsBetweenThisPriceRange.stream().map(rooms->modelMapper.map(rooms,
		// RoomPriceRangeDto.class)).collect(Collectors.toList());
		// return new ResponseEntity<>(room,HttpStatus.OK);

		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize,
				JpaSort.unsafe(Sort.Direction.ASC, "roomType.price_per_night"));
		Page<RoomDetailsEntity> roomsBetweenThisPriceRange = roomDao.findRoomBetweenPriceRangePage(min_price, max_price, pageable);

		int totalPages = roomsBetweenThisPriceRange.getTotalPages();
		if (safePage >= totalPages && totalPages > 0) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize,
					JpaSort.unsafe(Sort.Direction.ASC, "roomType.price_per_night"));
			roomsBetweenThisPriceRange = roomDao.findRoomBetweenPriceRangePage(min_price, max_price, pageable);
		}

		List<RoomPriceRangeDto> roomDtos = roomsBetweenThisPriceRange.getContent().stream().map(room -> {
			RoomPriceRangeDto dto = new RoomPriceRangeDto();
			dto.setRoom_number(room.getRoom_number());
			dto.setAvailable(room.is_available());
			if (room.getRoomType() != null) {
				dto.setType_name(room.getRoomType().getType_name());
				dto.setPrice_per_night(room.getRoomType().getPrice_per_night());
			}

			return dto;
		}).collect(Collectors.toList());

		RoomPriceRangePageResponse body = new RoomPriceRangePageResponse(
				roomDtos,
				roomsBetweenThisPriceRange.getNumber(),
				roomsBetweenThisPriceRange.getSize(),
				roomsBetweenThisPriceRange.getTotalPages(),
				roomsBetweenThisPriceRange.getTotalElements());
		return new ResponseEntity<>(body, HttpStatus.FOUND);
	}

	// For each room type, how many rooms exist in total and how many are currently available service
	public List<RoomTypeInventoryDto> AvailableRoomVSTotalRoomOfSpecificRoomType() {
		List<Object[]> roomDetails = roomDao.findAvailableAndTotalRoomForEachRoomTypeDao();
		// No data found
		if (roomDetails == null || roomDetails.isEmpty()) {
			throw new ResourceNotFoundException("No room types found in the system");
		}
		return roomDetails.stream().map(result -> {
			// null providing in the columns
			if (result[0] == null || result[1] == null || result[3] == null) {
				throw new DataIntegrityException("Incomplete room type data — required fields are null");
			} 

			try {
				return new RoomTypeInventoryDto((String) result[0], ((Number) result[1]).longValue(),
						result[2] != null ? ((Number) result[2]).longValue() : 0L, (BigDecimal) result[3]);
			} catch (ClassCastException e) {
				// type mismatch
				throw new DataIntegrityException("Unexpected data type in room inventory result: " + e.getMessage());
			}

		}).collect(Collectors.toList());
	}
	
	public ResponseEntity<?> roomsByCapacity(int guests, int page, int size) {
	    if (guests <= 0) {
	        throw new InvalidGuestCountException("Guest count must be at least 1." + guests);
	    }

	    int safePage = Math.max(0, page);
	    int safeSize = Math.min(Math.max(size, 1), 100);
	    Pageable pageable = PageRequest.of(safePage, safeSize,
	    		JpaSort.unsafe(Sort.Direction.DESC, "room_id"));
	    Page<RoomDetailsEntity> rooms = roomDao.getRoomsByMinCapacityPage(guests, pageable);

	    if (rooms.getTotalElements() == 0) {
	        throw new NoRoomFoundException("No available rooms for " + guests + " guests.");
	    }

	    int totalPages = rooms.getTotalPages();
	    if (safePage >= totalPages) {
	    	int lastPage = Math.max(0, totalPages - 1);
	    	pageable = PageRequest.of(lastPage, safeSize,
	    			JpaSort.unsafe(Sort.Direction.DESC, "room_id"));
	    	rooms = roomDao.getRoomsByMinCapacityPage(guests, pageable);
	    }

	    List<RoomDetails> roomDetails = rooms.getContent().stream()
	    		.map(room -> modelMapper.map(room, RoomDetails.class))
				.collect(Collectors.toList());

	    RoomPageResponse body = new RoomPageResponse(
	    		roomDetails,
	    		rooms.getNumber(),
	    		rooms.getSize(),
	    		rooms.getTotalPages(),
	    		rooms.getTotalElements());
	    return new ResponseEntity<>(body, HttpStatus.FOUND);
	}
	
	public ResponseEntity<?> roomsByMaxCapacity(int page, int size){
		int safePage = Math.max(0, page);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize,
				JpaSort.unsafe(Sort.Direction.DESC, "room_id"));
		Page<RoomDetailsEntity> rooms = roomDao.getAvailableRoomsWithMaxCapacityPage(pageable);
		
		if(rooms.getTotalElements() == 0) {
			throw new NoRoomFoundException("No available maximum capacity rooms found.");
		}

		int totalPages = rooms.getTotalPages();
		if (safePage >= totalPages) {
			int lastPage = Math.max(0, totalPages - 1);
			pageable = PageRequest.of(lastPage, safeSize,
					JpaSort.unsafe(Sort.Direction.DESC, "room_id"));
			rooms = roomDao.getAvailableRoomsWithMaxCapacityPage(pageable);
		}

		List<RoomDetails> roomDetails = rooms.getContent()
	            .stream()
	            .map(entity -> modelMapper.map(entity, RoomDetails.class))
	            .collect(Collectors.toList());

		RoomPageResponse body = new RoomPageResponse(
				roomDetails,
				rooms.getNumber(),
				rooms.getSize(),
				rooms.getTotalPages(),
				rooms.getTotalElements());
	    return new ResponseEntity<>(body, HttpStatus.FOUND);
	}
	
	
}