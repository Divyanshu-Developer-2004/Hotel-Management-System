package com.hotel.controller;

import com.hotel.exceptions.roomamenity.AmenityIdNotFoundException;
import com.hotel.exceptions.roomamenity.NoAmenitiesFoundForRoomException;
import com.hotel.exceptions.roomamenity.NoRoomAmenitiesFoundException;
import com.hotel.exceptions.roomamenity.NoRoomsFoundForAmenityException;
import com.hotel.services.RoomAmenityService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RoomAmenityController.class)
class RoomAmenityControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private RoomAmenityService roomAmenityService;

	// GET /api/roomamenities/getAllRoomAmenities

	@Nested
	@DisplayName("GET /api/roomamenities/getAllRoomAmenities")
	class GetAllRoomAmenities {

		@Test
		@DisplayName("default pagination should return 200")
		void defaultPagination_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("all room amenities")).when(roomAmenityService).getAllRoomAmenities(0, 10);

			mockMvc.perform(get("/api/roomamenities/getAllRoomAmenities")).andExpect(status().isOk());

			verify(roomAmenityService).getAllRoomAmenities(0, 10);
		}

		@Test
		@DisplayName("custom pagination should forward params to service")
		void customPagination_shouldForwardParams() throws Exception {
			doReturn(ResponseEntity.ok("room amenities page 1")).when(roomAmenityService).getAllRoomAmenities(1, 5);

			mockMvc.perform(get("/api/roomamenities/getAllRoomAmenities").param("page", "1").param("size", "5"))
					.andExpect(status().isOk());

			verify(roomAmenityService).getAllRoomAmenities(1, 5);
		}

		// NoRoomAmenitiesFoundException → GlobalExceptionHandler → 404.

		@Test
		@DisplayName("empty room-amenity table should return 404 (NoRoomAmenitiesFoundException)")
		void emptyTable_shouldReturn404() throws Exception {
			when(roomAmenityService.getAllRoomAmenities(0, 10))
					.thenThrow(new NoRoomAmenitiesFoundException("No room amenities found"));

			mockMvc.perform(get("/api/roomamenities/getAllRoomAmenities")).andExpect(status().isNotFound());
		}
	}

	// GET /api/roomamenities/getAmenitiesByRoomId/{room_id}

	@Nested
	@DisplayName("GET /api/roomamenities/getAmenitiesByRoomId/{room_id}")
	class GetAmenitiesByRoomId {

		@Test
		@DisplayName("valid room id should return 200 with amenities")
		void validRoomId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("amenities of room 101")).when(roomAmenityService).getAmenitiesByRoomId(101, 0,
					10);

			mockMvc.perform(get("/api/roomamenities/getAmenitiesByRoomId/101")).andExpect(status().isOk());

			verify(roomAmenityService).getAmenitiesByRoomId(101, 0, 10);
		}

		// NoAmenitiesFoundForRoomException → 404.

		@Test
		@DisplayName("room with no amenities should return 404 (NoAmenitiesFoundForRoomException)")
		void roomWithNoAmenities_shouldReturn404() throws Exception {
			when(roomAmenityService.getAmenitiesByRoomId(eq(999), anyInt(), anyInt()))
					.thenThrow(new NoAmenitiesFoundForRoomException("No amenities for room 999"));

			mockMvc.perform(get("/api/roomamenities/getAmenitiesByRoomId/999")).andExpect(status().isNotFound());
		}

		// Non-integer path variable → Spring type conversion → 400.

		@Test
		@DisplayName("non-numeric room id should return 400 (type conversion)")
		void nonNumericRoomId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/roomamenities/getAmenitiesByRoomId/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(roomAmenityService);
		}

		@Test
		@DisplayName("custom pagination should be forwarded to service")
		void customPagination_shouldForwardParams() throws Exception {
			doReturn(ResponseEntity.ok("amenities page 1")).when(roomAmenityService).getAmenitiesByRoomId(101, 1, 5);

			mockMvc.perform(get("/api/roomamenities/getAmenitiesByRoomId/101").param("page", "1").param("size", "5"))
					.andExpect(status().isOk());

			verify(roomAmenityService).getAmenitiesByRoomId(101, 1, 5);
		}
	}

	// GET /api/roomamenities/rooms-with-amenity/{amenity_id}

	@Nested
	@DisplayName("GET /api/roomamenities/rooms-with-amenity/{amenity_id}")
	class GetRoomsWithSpecificAmenity {

		@Test
		@DisplayName("valid amenity id should return 200 with rooms")
		void validAmenityId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("rooms with amenity 2")).when(roomAmenityService).getRoomUsingAmenityId(2, 0,
					10);

			mockMvc.perform(get("/api/roomamenities/rooms-with-amenity/2")).andExpect(status().isOk());

			verify(roomAmenityService).getRoomUsingAmenityId(2, 0, 10);
		}

		// AmenityIdNotFoundException for unknown amenity → 404.

		@Test
		@DisplayName("non-existent amenity id should return 404 (AmenityIdNotFoundException)")
		void nonExistentAmenityId_shouldReturn404() throws Exception {
			when(roomAmenityService.getRoomUsingAmenityId(eq(999), anyInt(), anyInt()))
					.thenThrow(new AmenityIdNotFoundException("Amenity 999 not found"));

			mockMvc.perform(get("/api/roomamenities/rooms-with-amenity/999")).andExpect(status().isNotFound());
		}

		// Amenity exists but has no linked rooms → NoRoomsFoundForAmenityException →
		// 404.

		@Test
		@DisplayName("amenity with no rooms should return 404 (NoRoomsFoundForAmenityException)")
		void amenityWithNoRooms_shouldReturn404() throws Exception {
			when(roomAmenityService.getRoomUsingAmenityId(eq(50), anyInt(), anyInt()))
					.thenThrow(new NoRoomsFoundForAmenityException("No rooms have amenity 50"));

			mockMvc.perform(get("/api/roomamenities/rooms-with-amenity/50")).andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("non-numeric amenity id should return 400")
		void nonNumericAmenityId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/roomamenities/rooms-with-amenity/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(roomAmenityService);
		}

		@Test
		@DisplayName("custom pagination should be forwarded to service")
		void customPagination_shouldForwardParams() throws Exception {
			doReturn(ResponseEntity.ok("rooms with amenity 2, page 1")).when(roomAmenityService)
					.getRoomUsingAmenityId(2, 1, 5);

			mockMvc.perform(get("/api/roomamenities/rooms-with-amenity/2").param("page", "1").param("size", "5"))
					.andExpect(status().isOk());

			verify(roomAmenityService).getRoomUsingAmenityId(2, 1, 5);
		}
	}

	// GET /api/roomamenities/rooms-amenity-count

	@Nested
	@DisplayName("GET /api/roomamenities/rooms-amenity-count")
	class GetRoomsWithAmenityCount {

		@Test
		@DisplayName("default pagination should return 200 with room amenity counts")
		void defaultPagination_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("room amenity counts")).when(roomAmenityService).getRoomsWithAmenityCount(0, 10);

			mockMvc.perform(get("/api/roomamenities/rooms-amenity-count")).andExpect(status().isOk());

			verify(roomAmenityService).getRoomsWithAmenityCount(0, 10);
		}

		@Test
		@DisplayName("custom pagination should be forwarded to service")
		void customPagination_shouldForwardParams() throws Exception {
			doReturn(ResponseEntity.ok("room amenity counts page 2")).when(roomAmenityService)
					.getRoomsWithAmenityCount(2, 3);

			mockMvc.perform(get("/api/roomamenities/rooms-amenity-count").param("page", "2").param("size", "3"))
					.andExpect(status().isOk());

			verify(roomAmenityService).getRoomsWithAmenityCount(2, 3);
		}

		// NoRoomAmenitiesFoundException when no mappings exist → 404.

		@Test
		@DisplayName("empty room-amenity table should return 404")
		void emptyTable_shouldReturn404() throws Exception {
			when(roomAmenityService.getRoomsWithAmenityCount(anyInt(), anyInt()))
					.thenThrow(new NoRoomAmenitiesFoundException("No room amenity data found"));

			mockMvc.perform(get("/api/roomamenities/rooms-amenity-count")).andExpect(status().isNotFound());
		}
	}
}
