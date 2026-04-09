package com.hotel.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hotel.entity.HotelAmenityDetailsEntity;
import com.hotel.entity.HotelDetailsEntity;

import jakarta.transaction.Transactional;
import jakarta.websocket.server.PathParam;

public interface HotelRepository extends JpaRepository<HotelDetailsEntity, Integer>{
	@Query("SELECT COUNT(h) > 0 FROM HotelDetailsEntity h WHERE h.name = :name AND h.location = :location")
	boolean existsByNameAndLocation(@Param("name") String name, @Param("location") String location);
	@Transactional
	@Modifying
	@Query("update HotelDetailsEntity hde set hde.description= :description where hde.hotel_id = :id")
	long updateDescriptionByUsingId(@PathParam("description") String description, @PathParam("id") int id);
	
	 List<HotelDetailsEntity> findByLocationIgnoreCase(String location);

	 Page<HotelDetailsEntity> findByLocationIgnoreCase(String location, Pageable pageable);

	 @Query("SELECT h FROM HotelDetailsEntity h WHERE LOWER(h.name) LIKE LOWER(CONCAT('%', :name, '%'))")
	 Page<HotelDetailsEntity> searchByName(@Param("name") String name, Pageable pageable);
}
