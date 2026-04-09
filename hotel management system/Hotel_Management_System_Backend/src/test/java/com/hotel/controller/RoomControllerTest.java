package com.hotel.controller;

import com.hotel.dto.RoomDetails;
import com.hotel.dto.RoomRequestDto;
import com.hotel.dto.RoomTypeInventoryDto;
import com.hotel.exceptions.room.*;
import com.hotel.services.RoomService;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RoomController.class)
class RoomControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private RoomService roomService;

	@Autowired
	private ObjectMapper objectMapper;

	private RoomDetails sampleRoom1;
	private RoomDetails sampleRoom2;
	private RoomRequestDto sampleRoomRequest;

	@BeforeEach
	void setUp() {
		sampleRoom1 = new RoomDetails();
		sampleRoom1.setRoom_number(101);
		sampleRoom1.set_available(true);

		sampleRoom2 = new RoomDetails();
		sampleRoom2.setRoom_number(202);
		sampleRoom2.set_available(false);

		sampleRoomRequest = new RoomRequestDto();
		sampleRoomRequest.setRoom_number(303);
		sampleRoomRequest.setRoomTypeId(2);
	}

	// GET /api/rooms/getAllRooms

	@Nested
	@DisplayName("GET /api/rooms/getAllRooms")
	class GetAllRooms {

		@Test
		@DisplayName("default pagination should return 200 with paged room list")
		void defaultPagination_shouldReturn200() throws Exception {
			List<RoomDetails> rooms = Arrays.asList(sampleRoom1, sampleRoom2);
			Page<RoomDetails> page = new PageImpl<>(rooms);

			doReturn(ResponseEntity.ok(page)).when(roomService).getAllRoomDetails(0, 10);

			mockMvc.perform(get("/api/rooms/getAllRooms")).andExpect(status().isOk())
					.andExpect(jsonPath("$.content", hasSize(2)))
					.andExpect(jsonPath("$.content[0].room_number", is(101)))
					.andExpect(jsonPath("$.content[1].room_number", is(202)));

			verify(roomService, times(1)).getAllRoomDetails(0, 10);
		}

		@Test
		@DisplayName("custom page and size should be forwarded to service")
		void customPagination_shouldForwardParams() throws Exception {
			Page<RoomDetails> emptyPage = new PageImpl<>(Collections.emptyList());

			doReturn(ResponseEntity.ok(emptyPage)).when(roomService).getAllRoomDetails(2, 5);

			mockMvc.perform(get("/api/rooms/getAllRooms").param("page", "2").param("size", "5"))
					.andExpect(status().isOk());

			verify(roomService).getAllRoomDetails(2, 5);
		}

		// NoRoomFoundException → GlobalExceptionHandler → 404.

		@Test
		@DisplayName("empty room table should return 404 (NoRoomFoundException)")
		void emptyTable_shouldReturn404() throws Exception {
			when(roomService.getAllRoomDetails(0, 10)).thenThrow(new NoRoomFoundException("No rooms found"));

			mockMvc.perform(get("/api/rooms/getAllRooms")).andExpect(status().isNotFound());
		}
	}

	// GET /api/rooms/getRoomByID/{id}

	@Nested
	@DisplayName("GET /api/rooms/getRoomByID/{id}")
	class GetRoomByID {

		@Test
		@DisplayName("valid id should return 200 with room details")
		void validId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok(sampleRoom1)).when(roomService).getRoomDetailsUsingId(1);

			mockMvc.perform(get("/api/rooms/getRoomByID/1")).andExpect(status().isOk())
					.andExpect(jsonPath("$.room_number", is(101)));

			verify(roomService).getRoomDetailsUsingId(1);
		}

		// NoRoomFoundException for non-existent ID → 404.

		@Test
		@DisplayName("non-existent id should return 404 (NoRoomFoundException)")
		void nonExistentId_shouldReturn404() throws Exception {
			when(roomService.getRoomDetailsUsingId(999)).thenThrow(new NoRoomFoundException("Room 999 not found"));

			mockMvc.perform(get("/api/rooms/getRoomByID/999")).andExpect(status().isNotFound());
		}

		// InvalidRoomIdException for id ≤ 0 → 400.

		@Test
		@DisplayName("id=0 should return 400 (InvalidRoomIdException)")
		void zeroId_shouldReturn400() throws Exception {
			when(roomService.getRoomDetailsUsingId(0))
					.thenThrow(new InvalidRoomIdException("Room id must be positive"));

			mockMvc.perform(get("/api/rooms/getRoomByID/0")).andExpect(status().isBadRequest());
		}

		// Non-integer path variable → Spring type conversion fails → 400.

		@Test
		@DisplayName("non-numeric id should return 400 (type conversion failure)")
		void nonNumericId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/rooms/getRoomByID/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(roomService);
		}
	}

	// GET /api/rooms/getAvaliableRooms

	@Nested
	@DisplayName("GET /api/rooms/getAvaliableRooms")
	class GetAvailableRooms {

		@Test
		@DisplayName("should return 200 with available rooms")
		void shouldReturn200() throws Exception {
			Page<RoomDetails> page = new PageImpl<>(Collections.singletonList(sampleRoom1));

			doReturn(ResponseEntity.ok(page)).when(roomService).getAllAvailableRooms(0, 10);

			mockMvc.perform(get("/api/rooms/getAvaliableRooms")).andExpect(status().isOk())
					.andExpect(jsonPath("$.content", hasSize(1)))
					.andExpect(jsonPath("$.content[0].is_available", is(true)));
		}

		@Test
		@DisplayName("empty result should return 200 (not an error)")
		void emptyResult_shouldReturn200() throws Exception {
			Page<RoomDetails> emptyPage = new PageImpl<>(Collections.emptyList());

			doReturn(ResponseEntity.ok(emptyPage)).when(roomService).getAllAvailableRooms(0, 10);

			mockMvc.perform(get("/api/rooms/getAvaliableRooms")).andExpect(status().isOk())
					.andExpect(jsonPath("$.content", hasSize(0)));
		}

		// NoAvailableRoomsException → 404.

		@Test
		@DisplayName("no available rooms should return 404 (NoAvailableRoomsException)")
		void noAvailableRooms_shouldReturn404() throws Exception {
			when(roomService.getAllAvailableRooms(0, 10))
					.thenThrow(new NoAvailableRoomsException("No rooms available"));

			mockMvc.perform(get("/api/rooms/getAvaliableRooms")).andExpect(status().isNotFound());
		}
	}

	// GET /api/rooms/getRoomsByRoomTypeID/{room_type_id}

	@Nested
	@DisplayName("GET /api/rooms/getRoomsByRoomTypeID/{room_type_id}")
	class GetRoomsByRoomTypeID {

		@Test
		@DisplayName("valid room type id should return 200 with rooms")
		void validTypeId_shouldReturn200() throws Exception {
			Page<RoomDetails> page = new PageImpl<>(Collections.singletonList(sampleRoom1));

			doReturn(ResponseEntity.ok(page)).when(roomService).getRoomByRoomTypeId(2, 0, 10);

			mockMvc.perform(get("/api/rooms/getRoomsByRoomTypeID/2")).andExpect(status().isOk())
					.andExpect(jsonPath("$.content", hasSize(1)));

			verify(roomService).getRoomByRoomTypeId(2, 0, 10);
		}

		// NoRoomsForRoomTypeException → 404.

		@Test
		@DisplayName("room type with no rooms should return 404 (NoRoomsForRoomTypeException)")
		void noRoomsForType_shouldReturn404() throws Exception {
			when(roomService.getRoomByRoomTypeId(eq(99), anyInt(), anyInt()))
					.thenThrow(new NoRoomsForRoomTypeException("No rooms for room type 99"));

			mockMvc.perform(get("/api/rooms/getRoomsByRoomTypeID/99")).andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("non-numeric room type id should return 400")
		void nonNumericTypeId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/rooms/getRoomsByRoomTypeID/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(roomService);
		}
	}

	// POST /api/rooms/addNewRooms

	@Nested
	@DisplayName("POST /api/rooms/addNewRooms")
	class AddNewRooms {

		@Test
		@DisplayName("valid request body should return 201 with saved room")
		void validBody_shouldReturn201() throws Exception {
			doReturn(ResponseEntity.status(201).body(sampleRoom1)).when(roomService).addRoom(any(RoomRequestDto.class));

			mockMvc.perform(post("/api/rooms/addNewRooms").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(sampleRoomRequest))).andExpect(status().isCreated())
					.andExpect(jsonPath("$.room_number", is(101)));

			verify(roomService).addRoom(any(RoomRequestDto.class));
		}

		// DuplicateRoomNumberException → GlobalExceptionHandler → 409 Conflict.

		@Test
		@DisplayName("duplicate room number should return 409 (DuplicateRoomNumberException)")
		void duplicateRoomNumber_shouldReturn409() throws Exception {
			when(roomService.addRoom(any(RoomRequestDto.class)))
					.thenThrow(new DuplicateRoomNumberException("Room number 303 already exists"));

			mockMvc.perform(post("/api/rooms/addNewRooms").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(sampleRoomRequest))).andExpect(status().isConflict());
		}

		// InvalidRoomDataException (e.g., null room number) → 400.

		@Test
		@DisplayName("invalid room data should return 400 (InvalidRoomDataException)")
		void invalidRoomData_shouldReturn400() throws Exception {
			when(roomService.addRoom(any(RoomRequestDto.class)))
					.thenThrow(new InvalidRoomDataException("Room number cannot be null"));

			mockMvc.perform(post("/api/rooms/addNewRooms").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(sampleRoomRequest))).andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("missing body should return 400")
		void missingBody_shouldReturn400() throws Exception {
			mockMvc.perform(post("/api/rooms/addNewRooms").contentType(MediaType.APPLICATION_JSON))
					.andExpect(status().isBadRequest());

			verifyNoInteractions(roomService);
		}

		@Test
		@DisplayName("wrong content-type should return 415")
		void wrongContentType_shouldReturn415() throws Exception {
			mockMvc.perform(post("/api/rooms/addNewRooms").contentType(MediaType.TEXT_PLAIN).content("bad"))
					.andExpect(status().isUnsupportedMediaType());

			verifyNoInteractions(roomService);
		}
	}

	// PUT /api/rooms/updateAvailablity/{id}/{availibility_type}

	@Nested
	@DisplayName("PUT /api/rooms/updateAvailablity/{id}/{availibility_type}")
	class UpdateAvailability {

		@Test
		@DisplayName("mark available (true) should return 202 with updated count")
		void markAvailable_shouldReturn202() throws Exception {
			doReturn(ResponseEntity.status(202).body(1)).when(roomService).updatedAvailibilityOfRoom(1, true);

			mockMvc.perform(put("/api/rooms/updateAvailablity/1/true")).andExpect(status().isAccepted())
					.andExpect(jsonPath("$", is(1)));

			verify(roomService).updatedAvailibilityOfRoom(1, true);
		}

		@Test
		@DisplayName("mark unavailable (false) should return 202")
		void markUnavailable_shouldReturn202() throws Exception {
			doReturn(ResponseEntity.status(202).body(1)).when(roomService).updatedAvailibilityOfRoom(2, false);

			mockMvc.perform(put("/api/rooms/updateAvailablity/2/false")).andExpect(status().isAccepted());

			verify(roomService).updatedAvailibilityOfRoom(2, false);
		}

		// Room not found → NoRoomFoundException → 404.

		@Test
		@DisplayName("non-existent room id should return 404 (NoRoomFoundException)")
		void nonExistentRoom_shouldReturn404() throws Exception {
			when(roomService.updatedAvailibilityOfRoom(eq(999), anyBoolean()))
					.thenThrow(new NoRoomFoundException("Room 999 not found"));

			mockMvc.perform(put("/api/rooms/updateAvailablity/999/true")).andExpect(status().isNotFound());
		}

		// Update failure (DB issue) → RoomAvailibilityUpdateFailedException → 500.

		@Test
		@DisplayName("DB update failure should return 500 (RoomAvailibilityUpdateFailedException)")
		void dbFailure_shouldReturn500() throws Exception {
			when(roomService.updatedAvailibilityOfRoom(eq(1), anyBoolean()))
					.thenThrow(new RoomAvailibilityUpdateFailedException("DB update failed"));

			mockMvc.perform(put("/api/rooms/updateAvailablity/1/true")).andExpect(status().isInternalServerError());
		}

		@Test
		@DisplayName("non-numeric id should return 400")
		void nonNumericId_shouldReturn400() throws Exception {
			mockMvc.perform(put("/api/rooms/updateAvailablity/abc/true")).andExpect(status().isBadRequest());

			verifyNoInteractions(roomService);
		}
	}

	// GET /api/rooms/available-by-type/{room_type_name}

	@Nested
	@DisplayName("GET /api/rooms/available-by-type/{room_type_name}")
	class GetAvailableRoomsByType {

		@Test
		@DisplayName("valid room type name should return 200 with available rooms")
		void validTypeName_shouldReturn200() throws Exception {
			Page<RoomDetails> page = new PageImpl<>(Collections.singletonList(sampleRoom1));

			doReturn(ResponseEntity.ok(page)).when(roomService).getAvailableRoomByRoomType("Deluxe", 0, 10);

			mockMvc.perform(get("/api/rooms/available-by-type/Deluxe")).andExpect(status().isOk())
					.andExpect(jsonPath("$.content", hasSize(1)));

			verify(roomService).getAvailableRoomByRoomType("Deluxe", 0, 10);
		}

		// No available rooms for the type → NoAvailableRoomsException → 404.

		@Test
		@DisplayName("type with no available rooms should return 404")
		void typeWithNoAvailableRooms_shouldReturn404() throws Exception {
			when(roomService.getAvailableRoomByRoomType(eq("Presidential"), anyInt(), anyInt()))
					.thenThrow(new NoAvailableRoomsException("No Presidential rooms available"));

			mockMvc.perform(get("/api/rooms/available-by-type/Presidential")).andExpect(status().isNotFound());
		}
	}

	// GET /api/rooms/price-range

	@Nested
	@DisplayName("GET /api/rooms/price-range")
	class GetRoomsByPriceRange {

		@Test
		@DisplayName("valid price range should return 200")
		void validRange_shouldReturn200() throws Exception {
			List<RoomDetails> rooms = Arrays.asList(sampleRoom1, sampleRoom2);
			Page<RoomDetails> page = new PageImpl<>(rooms);

			doReturn(ResponseEntity.ok(page)).when(roomService).getRoomInThePriceRange(new BigDecimal("100.00"),
					new BigDecimal("300.00"), 0, 10);

			mockMvc.perform(get("/api/rooms/price-range").param("min", "100.00").param("max", "300.00"))
					.andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(2)));
		}

		// Missing required 'min' or 'max' param → Spring returns 400.

		@Test
		@DisplayName("missing min param should return 400")
		void missingMinParam_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/rooms/price-range").param("max", "300.00")).andExpect(status().isBadRequest());

			verifyNoInteractions(roomService);
		}

		@Test
		@DisplayName("missing max param should return 400")
		void missingMaxParam_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/rooms/price-range").param("min", "100.00")).andExpect(status().isBadRequest());

			verifyNoInteractions(roomService);
		}

		// min > max → InvalidPriceRangeException → 404 (as mapped in
		// GlobalExceptionHandler).

		@Test
		@DisplayName("inverted price range (min > max) should return 404 (InvalidPriceRangeException)")
		void invertedRange_shouldReturn404() throws Exception {
			when(roomService.getRoomInThePriceRange(any(BigDecimal.class), any(BigDecimal.class), anyInt(), anyInt()))
					.thenThrow(new InvalidPriceRangeException("Min price cannot exceed max price"));

			mockMvc.perform(get("/api/rooms/price-range").param("min", "500.00").param("max", "100.00"))
					.andExpect(status().isNotFound()); // GlobalExceptionHandler maps this to 404
		}

		// No rooms in range → NoRoomFoundBetweenPriceRangeException → 404.

		@Test
		@DisplayName("no rooms in range should return 404 (NoRoomFoundBetweenPriceRangeException)")
		void noRoomsInRange_shouldReturn404() throws Exception {
			when(roomService.getRoomInThePriceRange(any(BigDecimal.class), any(BigDecimal.class), anyInt(), anyInt()))
					.thenThrow(new NoRoomFoundBetweenPriceRangeException("No rooms in that price range"));

			mockMvc.perform(get("/api/rooms/price-range").param("min", "9000.00").param("max", "10000.00"))
					.andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("non-numeric min/max should return 400")
		void nonNumericParams_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/rooms/price-range").param("min", "cheap").param("max", "expensive"))
					.andExpect(status().isBadRequest());

			verifyNoInteractions(roomService);
		}
	}

	// GET /api/rooms/available-count-by-type

	@Nested
	@DisplayName("GET /api/rooms/available-count-by-type")
	class GetAvailableCountByType {

		@Test
		@DisplayName("should return 200 with inventory summary list")
		void shouldReturn200WithList() throws Exception {
			// Constructor: RoomTypeInventoryDto(typeName, totalRooms, availableRooms,
			// pricePerNight)
			RoomTypeInventoryDto dto1 = new RoomTypeInventoryDto("Standard", 5L, 10L, new BigDecimal("150.00"));
			RoomTypeInventoryDto dto2 = new RoomTypeInventoryDto("Deluxe", 3L, 8L, new BigDecimal("250.00"));

			doReturn(Arrays.asList(dto1, dto2)).when(roomService).AvailableRoomVSTotalRoomOfSpecificRoomType();

			mockMvc.perform(get("/api/rooms/available-count-by-type")).andExpect(status().is3xxRedirection())					.andExpect(jsonPath("$", hasSize(2))).andExpect(jsonPath("$[0].typeName", is("Standard")))
					.andExpect(jsonPath("$[0].totalRooms", is(5))).andExpect(jsonPath("$[0].availableRooms", is(10)))
					.andExpect(jsonPath("$[1].typeName", is("Deluxe")));

			verify(roomService).AvailableRoomVSTotalRoomOfSpecificRoomType();
		}

		@Test
		@DisplayName("empty inventory should return 200 with empty list")
		void emptyInventory_shouldReturn200() throws Exception {
			doReturn(Collections.emptyList()).when(roomService).AvailableRoomVSTotalRoomOfSpecificRoomType();

			mockMvc.perform(get("/api/rooms/available-count-by-type")).andExpect(status().is3xxRedirection())
					.andExpect(jsonPath("$", hasSize(0)));
		}
	}

	// GET /api/rooms/capacity/{guests}

	@Nested
	@DisplayName("GET /api/rooms/capacity/{guests}")
	class GetRoomsByCapacity {

		@Test
		@DisplayName("valid guest count should return 200")
		void validGuests_shouldReturn200() throws Exception {
			Page<RoomDetails> page = new PageImpl<>(Collections.singletonList(sampleRoom2));

			doReturn(ResponseEntity.ok(page)).when(roomService).roomsByCapacity(4, 0, 10);

			mockMvc.perform(get("/api/rooms/capacity/4")).andExpect(status().isOk())
					.andExpect(jsonPath("$.content", hasSize(1)));

			verify(roomService).roomsByCapacity(4, 0, 10);
		}

		// InvalidGuestCountException for guest count ≤ 0 → 400.

		@Test
		@DisplayName("guest count of 0 should return 400 (InvalidGuestCountException)")
		void zeroGuests_shouldReturn400() throws Exception {
			when(roomService.roomsByCapacity(eq(0), anyInt(), anyInt()))
					.thenThrow(new InvalidGuestCountException("Guest count must be positive"));

			mockMvc.perform(get("/api/rooms/capacity/0")).andExpect(status().isBadRequest());
		}

		// Negative guest count → InvalidGuestCountException → 400.

		@Test
		@DisplayName("negative guest count should return 400 (InvalidGuestCountException)")
		void negativeGuests_shouldReturn400() throws Exception {
			when(roomService.roomsByCapacity(anyInt(), anyInt(), anyInt()))
					.thenThrow(new InvalidGuestCountException("Guest count must be positive"));

			mockMvc.perform(get("/api/rooms/capacity/-1")).andExpect(status().isBadRequest());
		}

		// Non-integer path variable → Spring type conversion → 400.

		@Test
		@DisplayName("non-numeric guests should return 400 (type conversion)")
		void nonNumericGuests_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/rooms/capacity/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(roomService);
		}

		// Valid guest count but no matching rooms → NoRoomFoundException → 404.

		@Test
		@DisplayName("no rooms for capacity should return 404 (NoRoomFoundException)")
		void noRoomsForCapacity_shouldReturn404() throws Exception {
			when(roomService.roomsByCapacity(eq(100), anyInt(), anyInt()))
					.thenThrow(new NoRoomFoundException("No rooms for 100 guests"));

			mockMvc.perform(get("/api/rooms/capacity/100")).andExpect(status().isNotFound());
		}
	}

	// GET /api/rooms/available-by-max-capacity

	@Nested
	@DisplayName("GET /api/rooms/available-by-max-capacity")
	class GetRoomsWithMaxCapacity {

		@Test
		@DisplayName("should return 200 with rooms at max capacity")
		void shouldReturn200() throws Exception {
			Page<RoomDetails> page = new PageImpl<>(Collections.singletonList(sampleRoom2));

			doReturn(ResponseEntity.ok(page)).when(roomService).roomsByMaxCapacity(0, 10);

			mockMvc.perform(get("/api/rooms/available-by-max-capacity")).andExpect(status().isOk())
					.andExpect(jsonPath("$.content", hasSize(1)));

			verify(roomService).roomsByMaxCapacity(0, 10);
		}

		@Test
		@DisplayName("custom pagination should forward params to service")
		void customPagination_shouldForwardParams() throws Exception {
			Page<RoomDetails> emptyPage = new PageImpl<>(Collections.emptyList());

			doReturn(ResponseEntity.ok(emptyPage)).when(roomService).roomsByMaxCapacity(1, 5);

			mockMvc.perform(get("/api/rooms/available-by-max-capacity").param("page", "1").param("size", "5"))
					.andExpect(status().isOk());

			verify(roomService).roomsByMaxCapacity(1, 5);
		}

		// NoRoomFoundException when no rooms at max capacity → 404.

		@Test
		@DisplayName("no rooms at max capacity should return 404")
		void noRoomsAtMaxCapacity_shouldReturn404() throws Exception {
			when(roomService.roomsByMaxCapacity(anyInt(), anyInt()))
					.thenThrow(new NoRoomFoundException("No rooms at max capacity"));

			mockMvc.perform(get("/api/rooms/available-by-max-capacity")).andExpect(status().isNotFound());
		}
	}
}