package com.hotel.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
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

import com.hotel.dao.RoomDao;
import com.hotel.dao.RoomTypeDao;
import com.hotel.dto.RoomDetails;
import com.hotel.dto.RoomPageResponse;
import com.hotel.dto.RoomPriceRangePageResponse;
import com.hotel.dto.RoomRequestDto;
import com.hotel.dto.RoomTypeInventoryDto;
import com.hotel.entity.RoomDetailsEntity;
import com.hotel.entity.RoomTypeDetailsEntity;
import com.hotel.exceptions.DataIntegrityException;
import com.hotel.exceptions.ResourceNotFoundException;
import com.hotel.exceptions.room.DuplicateRoomNumberException;
import com.hotel.exceptions.room.InvalidGuestCountException;
import com.hotel.exceptions.room.InvalidPriceRangeException;
import com.hotel.exceptions.room.InvalidRoomDataException;
import com.hotel.exceptions.room.InvalidRoomIdException;
import com.hotel.exceptions.room.NoAvailableRoomsException;
import com.hotel.exceptions.room.NoRoomFoundBetweenPriceRangeException;
import com.hotel.exceptions.room.NoRoomFoundException;
import com.hotel.exceptions.room.NoRoomsForRoomTypeException;
import com.hotel.exceptions.room.RoomAvailibilityUpdateFailedException;
import com.hotel.exceptions.roomtype.InvalidRoomTypeIdException;
import com.hotel.exceptions.roomtype.RoomTypeNotFoundException;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

	@Mock
	private RoomDao roomDao;

	@Mock
	private RoomTypeDao roomTypeDao;

	@Spy
	private ModelMapper modelMapper = new ModelMapper();

	@InjectMocks
	private RoomService roomService;

	private static RoomTypeDetailsEntity sampleRoomType(int id) {
		return new RoomTypeDetailsEntity(id, "Standard", "Basic", 2, new BigDecimal("80.00"));
	}

	private static RoomDetailsEntity sampleRoom(int roomId, int roomNumber, boolean available) {
		return new RoomDetailsEntity(roomId, roomNumber, available, sampleRoomType(1));
	}

	@Test
	void getAllRoomDetails_whenEmpty_throwsNoRoomFoundException() {
		Page<RoomDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(roomDao.getAllRoomsPage(any(Pageable.class))).thenReturn(empty);

		NoRoomFoundException ex = assertThrows(NoRoomFoundException.class,
				() -> roomService.getAllRoomDetails(0, 10));

		assertEquals("No Room Found", ex.getExceptionmsg());
	}

	@Test
	void getAllRoomDetails_whenData_returnsOk() {
		RoomDetailsEntity room = sampleRoom(1, 101, true);
		Page<RoomDetailsEntity> page = new PageImpl<>(List.of(room), PageRequest.of(0, 10), 1);
		when(roomDao.getAllRoomsPage(any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = roomService.getAllRoomDetails(0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals(101, ((RoomPageResponse) response.getBody()).getContent().get(0).getRoom_number());
	}

	@Test
	void getAllRoomDetails_whenPageBeyondLast_refetches() {
		RoomDetailsEntity row = sampleRoom(1, 101, true);
		when(roomDao.getAllRoomsPage(any(Pageable.class))).thenAnswer(invocation -> {
			Pageable p = invocation.getArgument(0);
			if (p.getPageNumber() == 2) {
				return new PageImpl<>(Collections.emptyList(), PageRequest.of(2, 10), 2);
			}
			return new PageImpl<>(List.of(row), PageRequest.of(0, 10), 2);
		});

		ResponseEntity<?> response = roomService.getAllRoomDetails(2, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals(0, ((RoomPageResponse) response.getBody()).getCurrentPage());
	}

	@Test
	void getRoomDetailsUsingId_whenInvalid_throwsInvalidRoomIdException() {
		assertThrows(InvalidRoomIdException.class, () -> roomService.getRoomDetailsUsingId(0));
	}

	@Test
	void getRoomDetailsUsingId_whenNotFound_throwsNoRoomFoundException() {
		when(roomDao.getRoomDetailsById(5)).thenReturn(null);

		assertThrows(NoRoomFoundException.class, () -> roomService.getRoomDetailsUsingId(5));
	}

	@Test
	void getRoomDetailsUsingId_whenFound_returnsOk() {
		RoomDetailsEntity room = sampleRoom(3, 303, true);
		when(roomDao.getRoomDetailsById(3)).thenReturn(room);

		ResponseEntity<RoomDetails> response = roomService.getRoomDetailsUsingId(3);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals(303, response.getBody().getRoom_number());
	}

	@Test
	void getAllAvailableRooms_whenEmpty_throwsNoAvailableRoomsException() {
		Page<RoomDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(roomDao.getAvailableRoomsPage(any(Pageable.class))).thenReturn(empty);

		assertThrows(NoAvailableRoomsException.class, () -> roomService.getAllAvailableRooms(0, 10));
	}

	@Test
	void getAllAvailableRooms_whenData_returnsOk() {
		RoomDetailsEntity room = sampleRoom(1, 101, true);
		Page<RoomDetailsEntity> page = new PageImpl<>(List.of(room), PageRequest.of(0, 10), 1);
		when(roomDao.getAvailableRoomsPage(any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = roomService.getAllAvailableRooms(0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
	}

	@Test
	void getRoomByRoomTypeId_whenInvalid_throwsInvalidRoomTypeIdException() {
		assertThrows(InvalidRoomTypeIdException.class, () -> roomService.getRoomByRoomTypeId(0, 0, 10));
	}

	@Test
	void getRoomByRoomTypeId_whenEmpty_throwsNoRoomsForRoomTypeException() {
		Page<RoomDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(roomDao.getRoomTypesByIdPage(eq(2), any(Pageable.class))).thenReturn(empty);

		assertThrows(NoRoomsForRoomTypeException.class, () -> roomService.getRoomByRoomTypeId(2, 0, 10));
	}

	@Test
	void getRoomByRoomTypeId_whenData_returnsOk() {
		RoomDetailsEntity room = sampleRoom(1, 101, true);
		Page<RoomDetailsEntity> page = new PageImpl<>(List.of(room), PageRequest.of(0, 10), 1);
		when(roomDao.getRoomTypesByIdPage(eq(2), any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = roomService.getRoomByRoomTypeId(2, 0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
	}

	@Test
	void updatedAvailibilityOfRoom_whenInvalidId_throws() {
		assertThrows(InvalidRoomIdException.class, () -> roomService.updatedAvailibilityOfRoom(0, true));
	}

	@Test
	void updatedAvailibilityOfRoom_whenNoRows_throwsRoomAvailibilityUpdateFailedException() {
		when(roomDao.updateRoomAvailibility(4, false)).thenReturn(0);

		assertThrows(RoomAvailibilityUpdateFailedException.class,
				() -> roomService.updatedAvailibilityOfRoom(4, false));
	}

	@Test
	void updatedAvailibilityOfRoom_whenUpdated_returnsAccepted() {
		when(roomDao.updateRoomAvailibility(4, true)).thenReturn(1);

		ResponseEntity<Integer> response = roomService.updatedAvailibilityOfRoom(4, true);

		assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
		assertEquals(1, response.getBody());
	}

	@Test
	void addRoom_whenNullDto_throwsInvalidRoomDataException() {
		assertThrows(InvalidRoomDataException.class, () -> roomService.addRoom(null));
	}

	@Test
	void addRoom_whenRoomNumberInvalid_throws() {
		RoomRequestDto dto = new RoomRequestDto(0, true, 1);
		assertThrows(InvalidRoomDataException.class, () -> roomService.addRoom(dto));
	}

	@Test
	void addRoom_whenRoomTypeIdInvalid_throwsInvalidRoomTypeIdException() {
		RoomRequestDto dto = new RoomRequestDto(200, true, 0);
		assertThrows(InvalidRoomTypeIdException.class, () -> roomService.addRoom(dto));
	}

	@Test
	void addRoom_whenDuplicateRoomNumber_throws() {
		RoomRequestDto dto = new RoomRequestDto(105, true, 1);
		when(roomDao.getAllRooms()).thenReturn(List.of(sampleRoom(1, 105, true)));

		assertThrows(DuplicateRoomNumberException.class, () -> roomService.addRoom(dto));
	}

	@Test
	void addRoom_whenRoomTypeNotFound_throwsRoomTypeNotFoundException() {
		RoomRequestDto dto = new RoomRequestDto(500, true, 99);
		when(roomDao.getAllRooms()).thenReturn(Collections.emptyList());
		when(roomDao.findRoomTypeById(99)).thenReturn(null);

		assertThrows(RoomTypeNotFoundException.class, () -> roomService.addRoom(dto));
	}

	@Test
	void addRoom_whenValid_returnsCreated() {
		RoomRequestDto dto = new RoomRequestDto(501, true, 1);
		when(roomDao.getAllRooms()).thenReturn(Collections.emptyList());
		RoomTypeDetailsEntity rt = sampleRoomType(1);
		when(roomDao.findRoomTypeById(1)).thenReturn(rt);
		RoomDetailsEntity saved = new RoomDetailsEntity(10, 501, true, rt);
		when(roomDao.saveRoom(any(RoomDetailsEntity.class))).thenReturn(saved);

		ResponseEntity<RoomDetails> response = roomService.addRoom(dto);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals(501, response.getBody().getRoom_number());
		verify(roomDao).saveRoom(any(RoomDetailsEntity.class));
	}

	@Test
	void getAvailableRoomByRoomType_whenTypeUnknown_throwsRoomTypeNotFoundException() {
		when(roomTypeDao.getRoomTypeUsingRoomTypeName(eq("Unknown"), eq(Pageable.unpaged())))
				.thenReturn(new PageImpl<>(Collections.emptyList()));

		assertThrows(RoomTypeNotFoundException.class,
				() -> roomService.getAvailableRoomByRoomType("Unknown", 0, 10));
	}

	@Test
	void getAvailableRoomByRoomType_whenTypeExists_returnsOk() {
		when(roomTypeDao.getRoomTypeUsingRoomTypeName(eq("Deluxe"), eq(Pageable.unpaged())))
				.thenReturn(new PageImpl<>(List.of(sampleRoomType(1))));
		RoomDetailsEntity room = sampleRoom(1, 101, true);
		Page<RoomDetailsEntity> page = new PageImpl<>(List.of(room), PageRequest.of(0, 10), 1);
		when(roomDao.findAvailableRoomByUsingRoomTypePage(eq("Deluxe"), any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = roomService.getAvailableRoomByRoomType("Deluxe", 0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
	}

	@Test
	void getRoomInThePriceRange_whenMinGreaterThanMax_throwsInvalidPriceRangeException() {
		assertThrows(InvalidPriceRangeException.class,
				() -> roomService.getRoomInThePriceRange(new BigDecimal("200"), new BigDecimal("100"), 0, 10));
	}

	@Test
	void getRoomInThePriceRange_whenNoTypesInRange_throws() {
		when(roomTypeDao.getRoomTypeInPriceRange(any(BigDecimal.class), any(BigDecimal.class), eq(Pageable.unpaged())))
				.thenReturn(new PageImpl<>(Collections.emptyList()));

		assertThrows(NoRoomFoundBetweenPriceRangeException.class,
				() -> roomService.getRoomInThePriceRange(new BigDecimal("10"), new BigDecimal("500"), 0, 10));
	}

	@Test
	void getRoomInThePriceRange_whenData_returnsRoomPriceRangePageResponse() {
		when(roomTypeDao.getRoomTypeInPriceRange(any(BigDecimal.class), any(BigDecimal.class), eq(Pageable.unpaged())))
				.thenReturn(new PageImpl<>(List.of(sampleRoomType(1))));
		RoomDetailsEntity room = sampleRoom(1, 101, true);
		Page<RoomDetailsEntity> page = new PageImpl<>(List.of(room), PageRequest.of(0, 10), 1);
		when(roomDao.findRoomBetweenPriceRangePage(any(BigDecimal.class), any(BigDecimal.class), any(Pageable.class)))
				.thenReturn(page);

		ResponseEntity<?> response = roomService.getRoomInThePriceRange(new BigDecimal("50"), new BigDecimal("200"), 0,
				10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		RoomPriceRangePageResponse body = (RoomPriceRangePageResponse) response.getBody();
		assertEquals(101, body.getContent().get(0).getRoom_number());
		assertEquals("Standard", body.getContent().get(0).getType_name());
	}

	@Test
	void availableRoomVSTotalRoomOfSpecificRoomType_whenEmpty_throwsResourceNotFoundException() {
		when(roomDao.findAvailableAndTotalRoomForEachRoomTypeDao()).thenReturn(Collections.emptyList());

		assertThrows(ResourceNotFoundException.class,
				() -> roomService.AvailableRoomVSTotalRoomOfSpecificRoomType());
	}

	@Test
	void availableRoomVSTotalRoomOfSpecificRoomType_whenNullColumn_throwsDataIntegrityException() {
		Object[] row = new Object[] { null, 5L, 2L, new BigDecimal("100") };
		List<Object[]> rows = new ArrayList<>();
		rows.add(row);
		when(roomDao.findAvailableAndTotalRoomForEachRoomTypeDao()).thenReturn(rows);

		assertThrows(DataIntegrityException.class, () -> roomService.AvailableRoomVSTotalRoomOfSpecificRoomType());
	}

	@Test
	void availableRoomVSTotalRoomOfSpecificRoomType_whenValid_returnsList() {
		Object[] row = new Object[] { "Deluxe", 10L, 4L, new BigDecimal("150.00") };
		List<Object[]> rows = new ArrayList<>();
		rows.add(row);
		when(roomDao.findAvailableAndTotalRoomForEachRoomTypeDao()).thenReturn(rows);

		List<RoomTypeInventoryDto> result = roomService.AvailableRoomVSTotalRoomOfSpecificRoomType();

		assertEquals(1, result.size());
		assertEquals("Deluxe", result.get(0).getTypeName());
		assertEquals(10L, result.get(0).getTotalRooms());
		assertEquals(4L, result.get(0).getAvailableRooms());
	}

	@Test
	void roomsByCapacity_whenInvalid_throwsInvalidGuestCountException() {
		InvalidGuestCountException ex = assertThrows(InvalidGuestCountException.class,
				() -> roomService.roomsByCapacity(0, 0, 10));

		assertEquals("Guest count must be at least 1." + 0, ex.getExceptionmsg());
	}

	@Test
	void roomsByCapacity_whenEmpty_throwsNoRoomFoundException() {
		Page<RoomDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(roomDao.getRoomsByMinCapacityPage(eq(3), any(Pageable.class))).thenReturn(empty);

		assertThrows(NoRoomFoundException.class, () -> roomService.roomsByCapacity(3, 0, 10));
	}

	@Test
	void roomsByCapacity_whenData_returnsOk() {
		RoomDetailsEntity room = sampleRoom(1, 101, true);
		Page<RoomDetailsEntity> page = new PageImpl<>(List.of(room), PageRequest.of(0, 10), 1);
		when(roomDao.getRoomsByMinCapacityPage(eq(2), any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = roomService.roomsByCapacity(2, 0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
	}

	@Test
	void roomsByMaxCapacity_whenEmpty_throwsNoRoomFoundException() {
		Page<RoomDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(roomDao.getAvailableRoomsWithMaxCapacityPage(any(Pageable.class))).thenReturn(empty);

		assertThrows(NoRoomFoundException.class, () -> roomService.roomsByMaxCapacity(0, 10));
	}

	@Test
	void roomsByMaxCapacity_whenData_returnsOk() {
		RoomDetailsEntity room = sampleRoom(1, 101, true);
		Page<RoomDetailsEntity> page = new PageImpl<>(List.of(room), PageRequest.of(0, 10), 1);
		when(roomDao.getAvailableRoomsWithMaxCapacityPage(any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = roomService.roomsByMaxCapacity(0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
	}
}
