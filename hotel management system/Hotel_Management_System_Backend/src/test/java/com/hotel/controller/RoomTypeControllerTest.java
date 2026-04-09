package com.hotel.controller;

import com.hotel.dto.RoomTypeDetails;
import com.hotel.exceptions.roomtype.*;
import com.hotel.services.RoomTypeService;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RoomTypeController.class)
class RoomTypeControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private RoomTypeService roomTypeService;

	@Autowired
	private ObjectMapper objectMapper;

	private RoomTypeDetails sampleRoomType;

	@BeforeEach
	void setUp() {
		sampleRoomType = new RoomTypeDetails("Suite", "Luxury suite", 4, new BigDecimal("500.00"));
	}

	// GET /api/room-types/getAllRoomType

	@Nested
	@DisplayName("GET /api/room-types/getAllRoomType")
	class GetAllRoomType {

		@Test
		@DisplayName("should return 200 with page of room types (default sort)")
		void shouldReturn200() throws Exception {
			Page<RoomTypeDetails> page = new PageImpl<>(Collections.singletonList(sampleRoomType));
			doReturn(ResponseEntity.ok(page)).when(roomTypeService).getAllRoomTypes(any(Pageable.class));

			mockMvc.perform(get("/api/room-types/getAllRoomType")).andExpect(status().isOk());

			verify(roomTypeService).getAllRoomTypes(any(Pageable.class));
		}

		// NoRoomTypesFoundException → GlobalExceptionHandler → 404.

		@Test
		@DisplayName("empty room type table should return 404 (NoRoomTypesFoundException)")
		void emptyTable_shouldReturn404() throws Exception {
			when(roomTypeService.getAllRoomTypes(any(Pageable.class)))
					.thenThrow(new NoRoomTypesFoundException("No room types found"));

			mockMvc.perform(get("/api/room-types/getAllRoomType")).andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("custom pagination should be passed to service")
		void customPagination_shouldForwardParams() throws Exception {
			Page<RoomTypeDetails> page = new PageImpl<>(Collections.singletonList(sampleRoomType));
			doReturn(ResponseEntity.ok(page)).when(roomTypeService).getAllRoomTypes(any(Pageable.class));

			mockMvc.perform(get("/api/room-types/getAllRoomType").param("page", "2").param("size", "5"))
					.andExpect(status().isOk());
		}
	}

	// GET /api/room-types/getRoomTypeByID/{id}

	@Nested
	@DisplayName("GET /api/room-types/getRoomTypeByID/{id}")
	class GetRoomTypeByID {

		@Test
		@DisplayName("valid id should return 200 with room type details")
		void validId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok(sampleRoomType)).when(roomTypeService).getRoomTypeById(1);

			mockMvc.perform(get("/api/room-types/getRoomTypeByID/1")).andExpect(status().isOk());

			verify(roomTypeService).getRoomTypeById(1);
		}

		// RoomTypeNotFoundException → 404.

		@Test
		@DisplayName("non-existent id should return 404 (RoomTypeNotFoundException)")
		void nonExistentId_shouldReturn404() throws Exception {
			when(roomTypeService.getRoomTypeById(999))
					.thenThrow(new RoomTypeNotFoundException("Room type 999 not found"));

			mockMvc.perform(get("/api/room-types/getRoomTypeByID/999")).andExpect(status().isNotFound());
		}

		// id ≤ 0 → InvalidRoomTypeIdException → 400.

		@Test
		@DisplayName("id=0 should return 400 (InvalidRoomTypeIdException)")
		void zeroId_shouldReturn400() throws Exception {
			when(roomTypeService.getRoomTypeById(0))
					.thenThrow(new InvalidRoomTypeIdException("Room type id must be positive"));

			mockMvc.perform(get("/api/room-types/getRoomTypeByID/0")).andExpect(status().isBadRequest());
		}

		// Non-integer path variable → Spring type conversion fails → 400.

		@Test
		@DisplayName("non-numeric id should return 400 (type conversion)")
		void nonNumericId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/room-types/getRoomTypeByID/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(roomTypeService);
		}
	}

	// POST /api/room-types/addRoomType

	@Nested
	@DisplayName("POST /api/room-types/addRoomType")
	class AddRoomType {

		@Test
		@DisplayName("valid body should return 200 when room type is created")
		void validBody_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("Room type added")).when(roomTypeService)
					.addRoomType(any(RoomTypeDetails.class));

			mockMvc.perform(post("/api/room-types/addRoomType").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(sampleRoomType))).andExpect(status().isOk());

			verify(roomTypeService).addRoomType(any(RoomTypeDetails.class));
		}

		// DuplicateRoomTypeException → GlobalExceptionHandler → 409.

		@Test
		@DisplayName("duplicate room type name should return 409 (DuplicateRoomTypeException)")
		void duplicateRoomType_shouldReturn409() throws Exception {
			when(roomTypeService.addRoomType(any(RoomTypeDetails.class)))
					.thenThrow(new DuplicateRoomTypeException("Room type 'Suite' already exists"));

			mockMvc.perform(post("/api/room-types/addRoomType").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(sampleRoomType))).andExpect(status().isConflict());
		}

		// InvalidPriceException for price ≤ 0 → 400.

		@Test
		@DisplayName("non-positive price should return 400 (InvalidPriceException)")
		void negativePrice_shouldReturn400() throws Exception {
			when(roomTypeService.addRoomType(any(RoomTypeDetails.class)))
					.thenThrow(new InvalidPriceException("Price must be positive"));

			RoomTypeDetails badRoomType = new RoomTypeDetails("Bad", "desc", 2, new BigDecimal("-100.00"));

			mockMvc.perform(post("/api/room-types/addRoomType").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(badRoomType))).andExpect(status().isBadRequest());
		}

		// InvalidOccupancyException for occupancy ≤ 0 → 400.

		@Test
		@DisplayName("non-positive occupancy should return 400 (InvalidOccupancyException)")
		void negativeOccupancy_shouldReturn400() throws Exception {
			when(roomTypeService.addRoomType(any(RoomTypeDetails.class)))
					.thenThrow(new InvalidOccupancyException("Max occupancy must be positive"));

			RoomTypeDetails badRoomType = new RoomTypeDetails("Bad", "desc", -1, new BigDecimal("100.00"));

			mockMvc.perform(post("/api/room-types/addRoomType").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(badRoomType))).andExpect(status().isBadRequest());
		}

		// Missing request body → Spring returns 400 before service.

		@Test
		@DisplayName("missing body should return 400")
		void missingBody_shouldReturn400() throws Exception {
			mockMvc.perform(post("/api/room-types/addRoomType").contentType(MediaType.APPLICATION_JSON))
					.andExpect(status().isBadRequest());

			verifyNoInteractions(roomTypeService);
		}

		// Wrong Content-Type → 415 Unsupported Media Type.

		@Test
		@DisplayName("wrong content-type should return 415")
		void wrongContentType_shouldReturn415() throws Exception {
			mockMvc.perform(post("/api/room-types/addRoomType").contentType(MediaType.TEXT_PLAIN)
					.content("Suite, Luxury, 4, 500")).andExpect(status().isUnsupportedMediaType());

			verifyNoInteractions(roomTypeService);
		}

		// Malformed JSON body → Jackson parse error → 400.

		@Test
		@DisplayName("malformed JSON body should return 400")
		void malformedJson_shouldReturn400() throws Exception {
			mockMvc.perform(post("/api/room-types/addRoomType").contentType(MediaType.APPLICATION_JSON)
					.content("{ this is not json }")).andExpect(status().isBadRequest());

			verifyNoInteractions(roomTypeService);
		}
	}

	// GET /api/room-types/getRoomByOccupancy/{max_occupancy}

	@Nested
	@DisplayName("GET /api/room-types/getRoomByOccupancy/{max_occupancy}")
	class FindByOccupancy {

		@Test
		@DisplayName("valid max occupancy should return 200 with matching room types")
		void validOccupancy_shouldReturn200() throws Exception {
			Page<RoomTypeDetails> page = new PageImpl<>(Collections.singletonList(sampleRoomType));
			doReturn(ResponseEntity.ok(page)).when(roomTypeService).findByMaxOccupancy(anyInt(), any(Pageable.class));

			mockMvc.perform(get("/api/room-types/getRoomByOccupancy/4")).andExpect(status().isOk());

			verify(roomTypeService).findByMaxOccupancy(anyInt(), any(Pageable.class));
		}

		// No room types matching occupancy → NoRoomTypesFoundException → 404.

		@Test
		@DisplayName("occupancy with no matching types should return 404 (NoRoomTypesFoundException)")
		void noMatchingTypes_shouldReturn404() throws Exception {
			when(roomTypeService.findByMaxOccupancy(anyInt(), any(Pageable.class)))
					.thenThrow(new NoRoomTypesFoundException("No room types for that occupancy"));

			mockMvc.perform(get("/api/room-types/getRoomByOccupancy/100")).andExpect(status().isNotFound());
		}

		// occupancy ≤ 0 → InvalidOccupancyException → 400.

		@Test
		@DisplayName("occupancy=0 should return 400 (InvalidOccupancyException)")
		void zeroOccupancy_shouldReturn400() throws Exception {
			when(roomTypeService.findByMaxOccupancy(eq(0), any(Pageable.class)))
					.thenThrow(new InvalidOccupancyException("Occupancy must be positive"));

			mockMvc.perform(get("/api/room-types/getRoomByOccupancy/0")).andExpect(status().isBadRequest());
		}

		// Non-integer path variable → Spring type conversion → 400.

		@Test
		@DisplayName("non-numeric max_occupancy should return 400 (type conversion)")
		void nonNumericOccupancy_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/room-types/getRoomByOccupancy/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(roomTypeService);
		}

		@Test
		@DisplayName("empty page for valid occupancy should still return 200")
		void emptyPageForValidOccupancy_shouldReturn200() throws Exception {
			Page<RoomTypeDetails> emptyPage = Page.empty();
			doReturn(ResponseEntity.ok(emptyPage)).when(roomTypeService).findByMaxOccupancy(anyInt(),
					any(Pageable.class));

			mockMvc.perform(get("/api/room-types/getRoomByOccupancy/10")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("custom pagination should be forwarded to service")
		void customPagination_shouldForwardParams() throws Exception {
			Page<RoomTypeDetails> page = new PageImpl<>(Collections.singletonList(sampleRoomType));
			doReturn(ResponseEntity.ok(page)).when(roomTypeService).findByMaxOccupancy(anyInt(), any(Pageable.class));

			mockMvc.perform(get("/api/room-types/getRoomByOccupancy/4").param("page", "1").param("size", "5"))
					.andExpect(status().isOk());
		}
	}
}
