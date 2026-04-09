package com.hotel.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;

import com.hotel.entity.RoomDetailsEntity;

public interface RoomRepository extends JpaRepository<RoomDetailsEntity, Integer> {

	@Query("SELECT r FROM RoomDetailsEntity r JOIN FETCH r.roomType")
	List<RoomDetailsEntity> findAllRoomsWithType();

	@Query(value = "SELECT r FROM RoomDetailsEntity r JOIN FETCH r.roomType",
		   countQuery = "SELECT COUNT(r) FROM RoomDetailsEntity r")
	Page<RoomDetailsEntity> findAllRoomsWithTypePage(Pageable pageable);

	@Query("SELECT r FROM RoomDetailsEntity r JOIN FETCH r.roomType WHERE r.room_id = :id")
	RoomDetailsEntity findRoomWithTypeById(@Param("id") int id);

	@Query("SELECT r FROM RoomDetailsEntity r JOIN FETCH r.roomType WHERE r.is_available = true")
	List<RoomDetailsEntity> findAllAvailableRooms();

	@Query(value = "SELECT r FROM RoomDetailsEntity r JOIN FETCH r.roomType WHERE r.is_available = true",
		   countQuery = "SELECT COUNT(r) FROM RoomDetailsEntity r WHERE r.is_available = true")
	Page<RoomDetailsEntity> findAllAvailableRoomsPage(Pageable pageable);

	@Query("SELECT r FROM RoomDetailsEntity r JOIN FETCH r.roomType WHERE r.roomType.roomTypeId = :id")
	List<RoomDetailsEntity> findRoomsByRoomTypeId(@Param("id") int id);

	@Query(value = "SELECT r FROM RoomDetailsEntity r JOIN FETCH r.roomType WHERE r.roomType.roomTypeId = :id",
		   countQuery = "SELECT COUNT(r) FROM RoomDetailsEntity r WHERE r.roomType.roomTypeId = :id")
	Page<RoomDetailsEntity> findRoomsByRoomTypeIdPage(@Param("id") int id, Pageable pageable);

	@Modifying
	@Transactional
	@Query("UPDATE RoomDetailsEntity r SET r.is_available = :val WHERE r.room_id = :id")
	int updateAvailabilityOfRoom(@Param("id") int id, @Param("val") boolean val);

	// Here we will find the available rooms by room type
	@Query("Select r from RoomDetailsEntity r JOIN FETCH r.roomType where r.roomType.type_name=:typeName AND r.is_available=true")
	List<RoomDetailsEntity> findAvailableRoomsByTypeName(@Param("typeName") String typeName);

	@Query(value = "Select r from RoomDetailsEntity r JOIN FETCH r.roomType where r.roomType.type_name=:typeName AND r.is_available=true",
		   countQuery = "SELECT COUNT(r) FROM RoomDetailsEntity r WHERE r.roomType.type_name=:typeName AND r.is_available=true")
	Page<RoomDetailsEntity> findAvailableRoomsByTypeNamePage(@Param("typeName") String typeName, Pageable pageable);

	// All rooms whose type falls within a price range
	@Query("Select r from RoomDetailsEntity r JOIN FETCH r.roomType "
			+ "where r.roomType.price_per_night BETWEEN :min_price AND :max_price ORDER BY r.roomType.price_per_night ASC")
	List<RoomDetailsEntity> findAllRoomsUnderThePriceRange(@Param("min_price") BigDecimal minPrice,
			@Param("max_price") BigDecimal maxPrice);

	@Query(value = "Select r from RoomDetailsEntity r JOIN FETCH r.roomType "
			+ "where r.roomType.price_per_night BETWEEN :min_price AND :max_price",
		   countQuery = "SELECT COUNT(r) FROM RoomDetailsEntity r "
		   		+ "WHERE r.roomType.price_per_night BETWEEN :min_price AND :max_price")
	Page<RoomDetailsEntity> findAllRoomsUnderThePriceRangePage(@Param("min_price") BigDecimal minPrice,
			@Param("max_price") BigDecimal maxPrice, Pageable pageable);

	// For each room type, how many rooms exist in total and how many are currently
	// available
	@Query("SELECT rt.type_name,COUNT(r.room_id),SUM(CASE WHEN r.is_available = true THEN 1 ELSE 0 END),rt.price_per_night FROM RoomDetailsEntity r "
			+ "JOIN r.roomType rt " + "GROUP BY rt.roomTypeId, rt.type_name, rt.price_per_night "
			+ "ORDER BY rt.price_per_night ASC")
	List<Object[]> findAvailableAndTotalRoomForEachRoomType();

	// sahil portion//
	@Query("SELECT r FROM RoomDetailsEntity r JOIN r.roomType rt "
			+ "WHERE rt.max_occupancy >= :guests AND r.is_available = true " + "ORDER BY rt.max_occupancy ASC")
	List<RoomDetailsEntity> findRoomsByMinCapacity(@Param("guests") int guests);

	@Query(value = "SELECT r FROM RoomDetailsEntity r JOIN r.roomType rt "
			+ "WHERE rt.max_occupancy >= :guests AND r.is_available = true",
		   countQuery = "SELECT COUNT(r) FROM RoomDetailsEntity r JOIN r.roomType rt "
		   		+ "WHERE rt.max_occupancy >= :guests AND r.is_available = true")
	Page<RoomDetailsEntity> findRoomsByMinCapacityPage(@Param("guests") int guests, Pageable pageable);
	
	// sahil portion//
	@Query("SELECT r FROM RoomDetailsEntity r JOIN r.roomType rt " + "WHERE rt.max_occupancy = "
			+ "(SELECT MAX(rt2.max_occupancy) FROM RoomTypeDetailsEntity rt2) " + "AND r.is_available = true")
	List<RoomDetailsEntity> findRoomsWithMaxCapacity();

	@Query(value = "SELECT r FROM RoomDetailsEntity r JOIN r.roomType rt "
			+ "WHERE rt.max_occupancy = (SELECT MAX(rt2.max_occupancy) FROM RoomTypeDetailsEntity rt2) "
			+ "AND r.is_available = true",
		   countQuery = "SELECT COUNT(r) FROM RoomDetailsEntity r JOIN r.roomType rt "
		   		+ "WHERE rt.max_occupancy = (SELECT MAX(rt2.max_occupancy) FROM RoomTypeDetailsEntity rt2) "
		   		+ "AND r.is_available = true")
	Page<RoomDetailsEntity> findRoomsWithMaxCapacityPage(Pageable pageable);

}