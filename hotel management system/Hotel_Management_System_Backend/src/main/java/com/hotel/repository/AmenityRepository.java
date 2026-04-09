package com.hotel.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hotel.entity.AmenityDetailsEntity;

public interface AmenityRepository extends JpaRepository<AmenityDetailsEntity, Integer>{
	
	public List<AmenityDetailsEntity> findByNameIgnoreCase(String name);
	

}
