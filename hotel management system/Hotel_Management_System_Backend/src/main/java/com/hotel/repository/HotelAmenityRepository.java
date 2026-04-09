package com.hotel.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hotel.entity.HotelAmenityDetailsEntity;
import com.hotel.entity.HotelAmenityEmbeddable;

public interface HotelAmenityRepository extends JpaRepository<HotelAmenityDetailsEntity, HotelAmenityEmbeddable> {
	 @Query("SELECT h FROM HotelAmenityDetailsEntity h WHERE h.id.hotel_id = :hotelId")
	    List<HotelAmenityDetailsEntity> findByHotelId(@Param("hotelId") int hotelId);

	 @Query(value = "SELECT * FROM hotelamenity WHERE hotel_id = :hotelId",
			 countQuery = "SELECT count(*) FROM hotelamenity WHERE hotel_id = :hotelId",
			 nativeQuery = true)
	 Page<HotelAmenityDetailsEntity> findPageByHotelId(@Param("hotelId") int hotelId, Pageable pageable);

	 @Query(value = "SELECT * FROM hotelamenity WHERE amenity_id = :amenityId",
			 countQuery = "SELECT count(*) FROM hotelamenity WHERE amenity_id = :amenityId",
			 nativeQuery = true)
	 Page<HotelAmenityDetailsEntity> findPageByAmenityId(@Param("amenityId") int amenityId, Pageable pageable);
}
