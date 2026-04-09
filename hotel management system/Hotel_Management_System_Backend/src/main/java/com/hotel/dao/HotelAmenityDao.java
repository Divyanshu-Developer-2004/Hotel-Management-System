package com.hotel.dao;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.hotel.entity.HotelAmenityDetailsEntity;
import com.hotel.repository.HotelAmenityRepository;

@Repository
public class HotelAmenityDao {
	@Autowired
    private HotelAmenityRepository hotelAmenityRepository;
    public List<HotelAmenityDetailsEntity> getAmenitiesByHotelId(int hotelId) {
        return hotelAmenityRepository.findByHotelId(hotelId);
    }

	public Page<HotelAmenityDetailsEntity> getAmenitiesByHotelIdPage(int hotelId, Pageable pageable) {
		return hotelAmenityRepository.findPageByHotelId(hotelId, pageable);
	}
	public Page<HotelAmenityDetailsEntity> getHotelsByAmenityIdPage(int amenityId, Pageable pageable) {
		return hotelAmenityRepository.findPageByAmenityId(amenityId, pageable);
	}

}
