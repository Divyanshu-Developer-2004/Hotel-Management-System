package com.hotel.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.hotel.dao.RoomTypeDao;
import com.hotel.dto.RoomTypeDetails;
import com.hotel.entity.RoomAmenityDetails;
import com.hotel.entity.RoomTypeDetailsEntity;
import com.hotel.exceptions.IdNotFoundInDbException;
import com.hotel.exceptions.roomtype.DuplicateRoomTypeException;
import com.hotel.exceptions.roomtype.InvalidOccupancyException;
import com.hotel.exceptions.roomtype.InvalidPriceException;
import com.hotel.exceptions.roomtype.InvalidRoomTypeIdException;
import com.hotel.exceptions.roomtype.NoRoomTypesFoundException;
import com.hotel.exceptions.roomtype.RoomTypeNotFoundException;

@Service
public class RoomTypeService {

    @Autowired
    private RoomTypeDao roomtypedao;
    @Autowired
    private ModelMapper mapper;
    
    private <T> Page<T> clampToLastPageIfOutOfBounds(Pageable pageable, Page<T> page, Function<Pageable, Page<T>> fetchPage) {
        if (!page.isEmpty() || page.getTotalElements() == 0 || pageable.getPageNumber() <= 0) {
            return page;
        }
        int lastPageIndex = Math.max(0, page.getTotalPages() - 1);
        if (lastPageIndex == pageable.getPageNumber()) {
            return page;
        }
        return fetchPage.apply(pageable.withPage(lastPageIndex));
    }

    public ResponseEntity<Page<RoomTypeDetails>> getAllRoomTypes(Pageable pageable) {
        Page<RoomTypeDetailsEntity> entityPage = roomtypedao.getAllRoomTypes(pageable);
        entityPage = clampToLastPageIfOutOfBounds(pageable, entityPage, roomtypedao::getAllRoomTypes);

        if (entityPage.isEmpty())
            throw new NoRoomTypesFoundException("No room types found in the system");

        Page<RoomTypeDetails> dtoPage = entityPage.map(room -> mapper.map(room, RoomTypeDetails.class));

        return new ResponseEntity<>(dtoPage, HttpStatus.FOUND);
    }

    public ResponseEntity<RoomTypeDetails> getRoomTypeById(int id) {

        if (id <= 0)
            throw new InvalidRoomTypeIdException("Room type ID must be greater than 0, provided: " + id);

        RoomTypeDetailsEntity entity = roomtypedao.getRoomTypeById(id);

        if (entity == null)
            throw new RoomTypeNotFoundException("Room type not found with id: " + id);

        RoomTypeDetails dto = mapper.map(entity, RoomTypeDetails.class);
        return new ResponseEntity<RoomTypeDetails>(dto, HttpStatus.FOUND);
    }

    public ResponseEntity<String> addRoomType(RoomTypeDetails dto) {

        if (dto.getMax_occupancy() <= 0)
            throw new InvalidOccupancyException("Max occupancy must be greater than 0, provided: " + dto.getMax_occupancy());

        if (dto.getPrice_per_night() == null || dto.getPrice_per_night().compareTo(BigDecimal.ZERO) <= 0)
            throw new InvalidPriceException("Price per night must be greater than 0, provided: " + dto.getPrice_per_night());

        boolean exists = roomtypedao.getAllRoomTypes()
                .stream()
                .anyMatch(r -> r.getType_name().equalsIgnoreCase(dto.getType_name()));

        if (exists)
            throw new DuplicateRoomTypeException("Room type already exists with name: " + dto.getType_name());

        RoomTypeDetailsEntity roomType = new RoomTypeDetailsEntity();
        roomType.setType_name(dto.getType_name());
        roomType.setDescription(dto.getDescription());
        roomType.setMax_occupancy(dto.getMax_occupancy());
        roomType.setPrice_per_night(dto.getPrice_per_night());
        roomtypedao.saveRoomType(roomType);

        return new ResponseEntity<String>("Room Type Added", HttpStatus.OK);
    }
    
    
    public ResponseEntity<Page<RoomTypeDetails>> findByMaxOccupancy(int max_occupancy, Pageable pageable) {
        
        Page<RoomTypeDetailsEntity> page = roomtypedao.findByUsingMaxOccupancy(max_occupancy, pageable);
        page = clampToLastPageIfOutOfBounds(pageable, page, p -> roomtypedao.findByUsingMaxOccupancy(max_occupancy, p));
        
        if (page.isEmpty()) {
            throw new IdNotFoundInDbException("Can't find room types with max occupancy: " + max_occupancy);
        }

        Page<RoomTypeDetails> dtoPage = page.map(entity -> {
            RoomTypeDetails dto = new RoomTypeDetails();
            dto.setType_name(entity.getType_name());
            dto.setDescription(entity.getDescription());
            dto.setMax_occupancy(entity.getMax_occupancy());
            dto.setPrice_per_night(entity.getPrice_per_night());
            return dto;
        });

        return new ResponseEntity<>(dtoPage, HttpStatus.OK);
    }
}