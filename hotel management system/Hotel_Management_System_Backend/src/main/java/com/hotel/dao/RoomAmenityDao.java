package com.hotel.dao;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.hotel.repository.AmenityRepository;
import com.hotel.repository.RoomAmenityRepository;
import com.hotel.entity.AmenityDetailsEntity;
import com.hotel.entity.RoomAmenityDetails;

@Repository
public class RoomAmenityDao {
	@Autowired
	RoomAmenityRepository roomAmenityRepository;

	@Autowired
	AmenityRepository amenityRepository;

	public Page<RoomAmenityDetails> getAmenitiesByRoomId(int roomId, Pageable pageable) {
		return roomAmenityRepository.findAmenitiesByRoomId(roomId, pageable);
	}

	public Page<RoomAmenityDetails> getAllRoomAmenities(Pageable pageable) {
		return roomAmenityRepository.findAllRoomAmenities(pageable);
	}

	public Page<RoomAmenityDetails> getRoomUsingSpecificAmenityId(int amenityId, Pageable pageable) {
		return roomAmenityRepository.findRoomsWithSpecificAmenityId(amenityId, pageable);
	}

	public Optional<AmenityDetailsEntity> getAmenityById(int amenityId) {
		return amenityRepository.findById(amenityId);
	}

	public Page<Object[]> findRoomsWithAmenityCountOfEach(Pageable pageable) {
		return roomAmenityRepository.findRoomsWithAmenityCount(pageable);
	}
}
