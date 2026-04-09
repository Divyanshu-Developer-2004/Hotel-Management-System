package com.hotel.dao;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.hotel.entity.HotelDetailsEntity;
import com.hotel.repository.HotelRepository;
@Repository
public class HotelDao {
	@Autowired
	HotelRepository hotelRepository;
	public void insertHotelDetails(HotelDetailsEntity hotelDetailsEntity) {
		HotelDetailsEntity hotDetailsEntity = hotelRepository.save(hotelDetailsEntity);
	}
	public boolean existsByNameAndLocation(String name, String location) {
	    return hotelRepository.existsByNameAndLocation(name, location);
	}
	public Page<HotelDetailsEntity> getAllHotelDetails(Pageable pageable) {
		return hotelRepository.findAll(pageable);
	}
	public long updateDescriptionByUsingId(String description, int id) {
		return hotelRepository.updateDescriptionByUsingId(description, id);
	}
	public Optional<HotelDetailsEntity> getHotelById(int id) {
		return hotelRepository.findById(id);
	}
	
	public Page<HotelDetailsEntity> getHotelsByLocationPage(String location, Pageable pageable) {
		return hotelRepository.findByLocationIgnoreCase(location, pageable);
	}

	public Page<HotelDetailsEntity> searchHotelsByName(String name, Pageable pageable) {
		return hotelRepository.searchByName(name, pageable);
	}

}
