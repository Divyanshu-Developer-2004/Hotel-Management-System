package com.hotel.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hotel.entity.RoomAmenityDetails;
import com.hotel.entity.RoomAmenityEmbeddable;

public interface RoomAmenityRepository extends JpaRepository<RoomAmenityDetails, RoomAmenityEmbeddable> {

	@Query(value = "SELECT ra FROM RoomAmenityDetails ra JOIN FETCH ra.amenity WHERE ra.id.room_id = :roomId", countQuery = "SELECT COUNT(ra) FROM RoomAmenityDetails ra WHERE ra.id.room_id = :roomId")
	Page<RoomAmenityDetails> findAmenitiesByRoomId(@Param("roomId") int roomId, Pageable pageable);

	@Query(value = "SELECT ra FROM RoomAmenityDetails ra JOIN FETCH ra.room JOIN FETCH ra.amenity", countQuery = "SELECT COUNT(ra) FROM RoomAmenityDetails ra")
	Page<RoomAmenityDetails> findAllRoomAmenities(Pageable pageable);

	// All rooms that have a specific amenity
	@Query(value = "Select rad FROM RoomAmenityDetails rad Join Fetch rad.room r Join Fetch rad.amenity a where a.amenity_id=:amenityId", countQuery = "SELECT COUNT(rad) FROM RoomAmenityDetails rad JOIN rad.amenity a WHERE a.amenity_id=:amenityId")
	Page<RoomAmenityDetails> findRoomsWithSpecificAmenityId(@Param("amenityId") int amenityId, Pageable pageable);

	// Each room with count of amenities it has
	// MySQL only_full_group_by rule:Every column in SELECT that is not inside an
	// aggregate function must be listed in GROUP BY.
	@Query(value = "Select r.room_number,r.roomType.type_name,COUNT(a.amenity_id) FROM RoomAmenityDetails rad Join rad.room r Join rad.amenity a GROUP BY r.room_id, r.room_number, r.roomType.type_name", countQuery = "SELECT COUNT(DISTINCT r.room_id) FROM RoomAmenityDetails rad Join rad.room r Join rad.amenity a")
	Page<Object[]> findRoomsWithAmenityCount(Pageable pageable);
}
