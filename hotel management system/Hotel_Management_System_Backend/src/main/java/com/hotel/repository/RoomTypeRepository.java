package com.hotel.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hotel.entity.RoomTypeDetailsEntity;


public interface RoomTypeRepository  extends JpaRepository<RoomTypeDetailsEntity, Integer>{
	
	@Query("SELECT h FROM RoomTypeDetailsEntity h WHERE h.max_occupancy = :max_occupancy")
	public Page<RoomTypeDetailsEntity> findByMax_Occupancy(int max_occupancy, Pageable pageable);

	@Query("Select rtde from RoomTypeDetailsEntity rtde where rtde.type_name=:typename")
	public Page<RoomTypeDetailsEntity> findRoomTypeByUsingTypename(@Param("typename")String type_name, Pageable pageable);
	
	@Query("Select rtde from RoomTypeDetailsEntity rtde where rtde.price_per_night BETWEEN :min_price AND :max_price ORDER BY rtde.price_per_night ASC")
	public Page<RoomTypeDetailsEntity> findRoomTypeInPriceRange(@Param("min_price") BigDecimal minPrice,@Param("max_price") BigDecimal maxPrice, Pageable pageable);
}
