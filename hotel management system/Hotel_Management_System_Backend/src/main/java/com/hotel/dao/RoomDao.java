package com.hotel.dao;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.hotel.repository.RoomRepository;
import com.hotel.repository.RoomTypeRepository;
import com.hotel.entity.RoomDetailsEntity;
import com.hotel.entity.RoomTypeDetailsEntity;
import com.hotel.exceptions.roomtype.RoomTypeNotFoundException;

@Repository
public class RoomDao {

	@Autowired
	private RoomRepository roomRepository;
   
    @Autowired
    private RoomTypeRepository roomTypeRepository;

	public List<RoomDetailsEntity> getAllRooms() {
		return roomRepository.findAllRoomsWithType();
	}

	public Page<RoomDetailsEntity> getAllRoomsPage(Pageable pageable) {
		return roomRepository.findAllRoomsWithTypePage(pageable);
	}
	
	public RoomDetailsEntity getRoomDetailsById(int id) {
		return roomRepository.findRoomWithTypeById(id);
	}
	
	public List<RoomDetailsEntity> getAvailableRooms() {
		return roomRepository.findAllAvailableRooms();
	}

	public Page<RoomDetailsEntity> getAvailableRoomsPage(Pageable pageable) {
		return roomRepository.findAllAvailableRoomsPage(pageable);
	}
	
	public List<RoomDetailsEntity> getRoomTypesById(int id) {
		return roomRepository.findRoomsByRoomTypeId(id);
	}

	public Page<RoomDetailsEntity> getRoomTypesByIdPage(int id, Pageable pageable) {
		return roomRepository.findRoomsByRoomTypeIdPage(id, pageable);
	}
	
	@Transactional
	public int updateRoomAvailibility(int id,boolean type) {
		return roomRepository.updateAvailabilityOfRoom(id, type);
	}
  
 
    public RoomDetailsEntity saveRoom(RoomDetailsEntity room) {
        return roomRepository.save(room);
    }

    public RoomTypeDetailsEntity findRoomTypeById(int roomTypeDetails) {
        return roomTypeRepository.findById(roomTypeDetails)
                .orElseThrow(() -> new RoomTypeNotFoundException(
                    "RoomType not found with id: " + roomTypeDetails
                ));
    }
    
    
    public List<RoomDetailsEntity> findAvailableRoomByUsingRoomType(String room_type){
    	return roomRepository.findAvailableRoomsByTypeName(room_type);	
    }

    public Page<RoomDetailsEntity> findAvailableRoomByUsingRoomTypePage(String room_type, Pageable pageable){
    	return roomRepository.findAvailableRoomsByTypeNamePage(room_type, pageable);
    }
    
    
    public List<RoomDetailsEntity> findRoomBetweenPriceRange(BigDecimal min_price,BigDecimal max_price){
    	return roomRepository.findAllRoomsUnderThePriceRange(min_price,max_price);
    }

    public Page<RoomDetailsEntity> findRoomBetweenPriceRangePage(BigDecimal min_price, BigDecimal max_price, Pageable pageable){
    	return roomRepository.findAllRoomsUnderThePriceRangePage(min_price, max_price, pageable);
    }
    
    public List<Object[]>findAvailableAndTotalRoomForEachRoomTypeDao(){
    	 return roomRepository.findAvailableAndTotalRoomForEachRoomType();
    }
    
    /*Sahil portion*/
    public List<RoomDetailsEntity> getRoomsByMinCapacity(int guests) {
        return roomRepository.findRoomsByMinCapacity(guests);
    }

    public Page<RoomDetailsEntity> getRoomsByMinCapacityPage(int guests, Pageable pageable) {
        return roomRepository.findRoomsByMinCapacityPage(guests, pageable);
    }
    /*Sahil portion*/
    public List<RoomDetailsEntity> getAvailableRoomsWithMaxCapacity(){
    	return roomRepository.findRoomsWithMaxCapacity();
    }

    public Page<RoomDetailsEntity> getAvailableRoomsWithMaxCapacityPage(Pageable pageable){
    	return roomRepository.findRoomsWithMaxCapacityPage(pageable);
    }
}