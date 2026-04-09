package com.hotel.dao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.hotel.entity.RoomTypeDetailsEntity;
import com.hotel.exceptions.roomtype.RoomTypeNotFoundException;
import com.hotel.repository.RoomTypeRepository;

@Repository
public class RoomTypeDao {

    @Autowired
    private RoomTypeRepository roomTypeRepository;

    public RoomTypeDetailsEntity saveRoomType(RoomTypeDetailsEntity roomType) {
        return roomTypeRepository.save(roomType);
    }

    public Page<RoomTypeDetailsEntity> getAllRoomTypes(Pageable pageable) {
        return roomTypeRepository.findAll(pageable);
    }
    
    public List<RoomTypeDetailsEntity> getAllRoomTypes() {
        return roomTypeRepository.findAll();
    }
    
    
    public RoomTypeDetailsEntity getRoomTypeById(int id) {
        return roomTypeRepository.findById(id)
                .orElseThrow(() -> new RoomTypeNotFoundException(
                        "Room type not found with id: " + id
                ));
    }
    
    public Page<RoomTypeDetailsEntity> findByUsingMaxOccupancy(int max_occupancy, Pageable pageable) {
    	return roomTypeRepository.findByMax_Occupancy(max_occupancy, pageable);
    }
    
    public Page<RoomTypeDetailsEntity> getRoomTypeUsingRoomTypeName(String room_type_name, Pageable pageable){
    	return roomTypeRepository.findRoomTypeByUsingTypename(room_type_name, pageable);
    }
    
    public Page<RoomTypeDetailsEntity> getRoomTypeInPriceRange(BigDecimal min_price, BigDecimal max_price, Pageable pageable){
    	return roomTypeRepository.findRoomTypeInPriceRange(min_price, max_price, pageable);
    }
}
