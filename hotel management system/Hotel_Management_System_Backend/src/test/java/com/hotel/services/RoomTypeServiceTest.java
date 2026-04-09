package com.hotel.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.hotel.dao.RoomTypeDao;
import com.hotel.dto.RoomTypeDetails;
import com.hotel.entity.RoomTypeDetailsEntity;
import com.hotel.exceptions.IdNotFoundInDbException;
import com.hotel.exceptions.roomtype.DuplicateRoomTypeException;
import com.hotel.exceptions.roomtype.InvalidOccupancyException;
import com.hotel.exceptions.roomtype.InvalidPriceException;
import com.hotel.exceptions.roomtype.InvalidRoomTypeIdException;
import com.hotel.exceptions.roomtype.NoRoomTypesFoundException;
import com.hotel.exceptions.roomtype.RoomTypeNotFoundException;

@ExtendWith(MockitoExtension.class)
class RoomTypeServiceTest {

	@Mock
	private RoomTypeDao roomtypedao;

	@Spy
	private ModelMapper mapper = new ModelMapper();

	@InjectMocks
	private RoomTypeService roomTypeService;

	private static RoomTypeDetailsEntity sampleEntity() {
		return new RoomTypeDetailsEntity(1, "Deluxe", "Spacious", 4, new BigDecimal("199.99"));
	}

	private static RoomTypeDetails validDto() {
		return new RoomTypeDetails("Suite", "Nice", 2, new BigDecimal("150.00"));
	}

	@Test
	void getAllRoomTypes_whenEmpty_throwsNoRoomTypesFoundException() {
		Page<RoomTypeDetailsEntity> empty = new PageImpl<>(Collections.emptyList());
		when(roomtypedao.getAllRoomTypes(any(Pageable.class))).thenReturn(empty);

		NoRoomTypesFoundException ex = assertThrows(NoRoomTypesFoundException.class,
				() -> roomTypeService.getAllRoomTypes(PageRequest.of(0, 10)));

		assertEquals("No room types found in the system", ex.getException_message());
	}

	@Test
	void getAllRoomTypes_whenData_returnsFoundWithMappedPage() {
		RoomTypeDetailsEntity entity = sampleEntity();
		Page<RoomTypeDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 5), 1);
		when(roomtypedao.getAllRoomTypes(any(Pageable.class))).thenReturn(page);

		ResponseEntity<Page<RoomTypeDetails>> response = roomTypeService.getAllRoomTypes(PageRequest.of(0, 5));

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(1, response.getBody().getTotalElements());
		assertEquals("Deluxe", response.getBody().getContent().get(0).getType_name());
	}
	
	@Test
	void getAllRoomTypes_whenRequestedPageOutOfBounds_returnsLastPage() {
		RoomTypeDetailsEntity entity = sampleEntity();
		Pageable requested = PageRequest.of(5, 2);
		Page<RoomTypeDetailsEntity> outOfBounds = new PageImpl<>(Collections.emptyList(), requested, 3);
		Page<RoomTypeDetailsEntity> lastPage = new PageImpl<>(List.of(entity), PageRequest.of(1, 2), 3);
		when(roomtypedao.getAllRoomTypes(any(Pageable.class))).thenReturn(outOfBounds, lastPage);
		
		ResponseEntity<Page<RoomTypeDetails>> response = roomTypeService.getAllRoomTypes(requested);
		
		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(1, response.getBody().getNumber());
		assertEquals(1, response.getBody().getContent().size());
		verify(roomtypedao, times(2)).getAllRoomTypes(any(Pageable.class));
	}

	@Test
	void getRoomTypeById_whenIdNotPositive_throwsInvalidRoomTypeIdException() {
		InvalidRoomTypeIdException ex = assertThrows(InvalidRoomTypeIdException.class,
				() -> roomTypeService.getRoomTypeById(0));

		assertEquals("Room type ID must be greater than 0, provided: 0", ex.getException_message());
	}

	@Test
	void getRoomTypeById_whenNotFound_throwsRoomTypeNotFoundException() {
		when(roomtypedao.getRoomTypeById(99)).thenReturn(null);

		RoomTypeNotFoundException ex = assertThrows(RoomTypeNotFoundException.class,
				() -> roomTypeService.getRoomTypeById(99));

		assertEquals("Room type not found with id: 99", ex.getException_message());
	}

	@Test
	void getRoomTypeById_whenFound_returnsDto() {
		RoomTypeDetailsEntity entity = sampleEntity();
		when(roomtypedao.getRoomTypeById(1)).thenReturn(entity);

		ResponseEntity<RoomTypeDetails> response = roomTypeService.getRoomTypeById(1);

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals("Deluxe", response.getBody().getType_name());
		assertEquals(4, response.getBody().getMax_occupancy());
	}

	@Test
	void addRoomType_whenMaxOccupancyInvalid_throwsInvalidOccupancyException() {
		RoomTypeDetails dto = new RoomTypeDetails("A", "B", 0, new BigDecimal("10"));

		InvalidOccupancyException ex = assertThrows(InvalidOccupancyException.class,
				() -> roomTypeService.addRoomType(dto));

		assertEquals("Max occupancy must be greater than 0, provided: 0", ex.getException_message());
	}

	@Test
	void addRoomType_whenPriceNull_throwsInvalidPriceException() {
		RoomTypeDetails dto = new RoomTypeDetails("A", "B", 2, null);

		InvalidPriceException ex = assertThrows(InvalidPriceException.class,
				() -> roomTypeService.addRoomType(dto));

		assertEquals("Price per night must be greater than 0, provided: null", ex.getException_message());
	}

	@Test
	void addRoomType_whenPriceNotPositive_throwsInvalidPriceException() {
		RoomTypeDetails dto = new RoomTypeDetails("A", "B", 2, BigDecimal.ZERO);

		InvalidPriceException ex = assertThrows(InvalidPriceException.class,
				() -> roomTypeService.addRoomType(dto));

		assertEquals("Price per night must be greater than 0, provided: 0", ex.getException_message());
	}

	@Test
	void addRoomType_whenDuplicateName_throwsDuplicateRoomTypeException() {
		RoomTypeDetails dto = validDto();
		RoomTypeDetailsEntity existing = new RoomTypeDetailsEntity(1, "suite", "Old", 1, new BigDecimal("50"));
		when(roomtypedao.getAllRoomTypes()).thenReturn(List.of(existing));

		DuplicateRoomTypeException ex = assertThrows(DuplicateRoomTypeException.class,
				() -> roomTypeService.addRoomType(dto));

		assertEquals("Room type already exists with name: Suite", ex.getException_message());
	}

	@Test
	void addRoomType_whenValid_savesAndReturnsOk() {
		RoomTypeDetails dto = validDto();
		when(roomtypedao.getAllRoomTypes()).thenReturn(Collections.emptyList());

		ResponseEntity<String> response = roomTypeService.addRoomType(dto);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals("Room Type Added", response.getBody());
		verify(roomtypedao).saveRoomType(any(RoomTypeDetailsEntity.class));
	}

	@Test
	void findByMaxOccupancy_whenEmpty_throwsIdNotFoundInDbException() {
		Page<RoomTypeDetailsEntity> empty = new PageImpl<>(Collections.emptyList());
		when(roomtypedao.findByUsingMaxOccupancy(3, PageRequest.of(0, 10))).thenReturn(empty);

		IdNotFoundInDbException ex = assertThrows(IdNotFoundInDbException.class,
				() -> roomTypeService.findByMaxOccupancy(3, PageRequest.of(0, 10)));

		assertEquals("Can't find room types with max occupancy: 3", ex.getException_message());
	}

	@Test
	void findByMaxOccupancy_whenMatches_returnsOkPage() {
		RoomTypeDetailsEntity entity = sampleEntity();
		Page<RoomTypeDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(roomtypedao.findByUsingMaxOccupancy(4, PageRequest.of(0, 10))).thenReturn(page);

		ResponseEntity<Page<RoomTypeDetails>> response = roomTypeService.findByMaxOccupancy(4, PageRequest.of(0, 10));

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(1, response.getBody().getContent().size());
		assertEquals("Deluxe", response.getBody().getContent().get(0).getType_name());
		assertEquals(4, response.getBody().getContent().get(0).getMax_occupancy());
	}
}
