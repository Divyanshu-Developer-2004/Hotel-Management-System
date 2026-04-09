package com.hotel.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.hotel.dto.RoomTypeDetails;
import com.hotel.services.RoomTypeService;

@RestController
@RequestMapping("/api/room-types")
public class RoomTypeController {

    @Autowired
    private RoomTypeService roomTypeService;

    @GetMapping("/getAllRoomType")
    public ResponseEntity<Page<RoomTypeDetails>> getAllRoomType(
            @PageableDefault(size = 10, sort = "roomTypeId") Pageable pageable) {
        return roomTypeService.getAllRoomTypes(pageable);
    }

    @GetMapping("/getRoomTypeByID/{id}")
    public ResponseEntity<?> getRoomTypeByID(@PathVariable("id") int id) {
        return roomTypeService.getRoomTypeById(id);
    }

    @PostMapping("/addRoomType")
    public ResponseEntity<?> addRoomType(@RequestBody RoomTypeDetails dto) {
        return roomTypeService.addRoomType(dto);
    }
    
    @GetMapping("/getRoomByOccupancy/{max_occupancy}")
    public ResponseEntity<Page<RoomTypeDetails>> findByOccupancy(
            @PathVariable("max_occupancy") int max_occupancy,
            @PageableDefault(size = 10, sort = "roomTypeId") Pageable pageable) {
    	return roomTypeService.findByMaxOccupancy(max_occupancy, pageable);
    }
    
}