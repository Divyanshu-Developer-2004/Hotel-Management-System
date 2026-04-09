package com.hotel.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.hotel.entity.AmenityDetailsEntity;
import com.hotel.repository.AmenityRepository;

@Repository
public class AmenityDao {
	
	@Autowired
	AmenityRepository amenityRepository;

	public Page<AmenityDetailsEntity> getAllAmenityDetails(Pageable pageable) {
		return amenityRepository.findAll(pageable);
	}
	public void insertAmenityDetails(AmenityDetailsEntity amenityDetailsEntity) {
		AmenityDetailsEntity amDetailsEntity = amenityRepository.save(amenityDetailsEntity);
	}
	public Optional<AmenityDetailsEntity> getAmenitiesById(int id) {
		return amenityRepository.findById(id);
	}
	
	public List<AmenityDetailsEntity> findByName(String name) {
		return amenityRepository.findByNameIgnoreCase(name);
	}
	
	

}
