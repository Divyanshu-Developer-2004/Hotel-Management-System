package com.hotel.controller;

import com.hotel.dto.HotelDetails;
import com.hotel.exceptions.hotelservice.DuplicateHotelException;
import com.hotel.exceptions.hotelservice.HotelNotFoundException;
import com.hotel.exceptions.hotelservice.HotelUpdateFailedException;
import com.hotel.exceptions.hotelservice.NoHotelsFoundException;
import com.hotel.services.HotelAmenityService;
import com.hotel.services.HotelService;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HotelController.class)
class HotelControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private HotelService hotelService;

	@MockitoBean
	private HotelAmenityService hotelAmenityService;

	@Autowired
	private ObjectMapper objectMapper;

	private HotelDetails sampleHotel;

	@BeforeEach
	void setUp() {
		sampleHotel = new HotelDetails("Grand Palace", "New York", "A luxurious 5-star hotel");
	}

	@Nested
	@DisplayName("GET /api/hotels/getAllHotels")
	class GetAllHotels {

		@Test
		@DisplayName("should return 200 with default pagination")
		void defaultPagination_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("hotel list")).when(hotelService).getAllHotelDetails(0, 10);

			mockMvc.perform(get("/api/hotels/getAllHotels")).andExpect(status().isOk());

			verify(hotelService).getAllHotelDetails(0, 10);
		}

		@Test
		@DisplayName("should forward custom page and size to service")
		void customPagination_shouldForwardParams() throws Exception {
			doReturn(ResponseEntity.ok("hotel list page 1")).when(hotelService).getAllHotelDetails(1, 5);

			mockMvc.perform(get("/api/hotels/getAllHotels").param("page", "1").param("size", "5"))
					.andExpect(status().isOk());

			verify(hotelService).getAllHotelDetails(1, 5);
		}

		@Test
		@DisplayName("should return 404 when no hotels exist (NoHotelsFoundException)")
		void whenNoHotels_shouldReturn404() throws Exception {
			when(hotelService.getAllHotelDetails(0, 10)).thenThrow(new NoHotelsFoundException("No hotels found"));

			mockMvc.perform(get("/api/hotels/getAllHotels")).andExpect(status().isNotFound());
		}
	}

	@Nested
	@DisplayName("GET /api/hotels/getHotelsByID/{id}")
	class GetHotelByID {

		@Test
		@DisplayName("valid id should return 200 with hotel details")
		void validId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok(sampleHotel)).when(hotelService).getHotelById(1);

			mockMvc.perform(get("/api/hotels/getHotelsByID/1")).andExpect(status().isOk());

			verify(hotelService).getHotelById(1);
		}

		@Test
		@DisplayName("non-existent id should return 404 (HotelNotFoundException)")
		void nonExistentId_shouldReturn404() throws Exception {
			when(hotelService.getHotelById(999)).thenThrow(new HotelNotFoundException("Hotel not found with id: 999"));

			mockMvc.perform(get("/api/hotels/getHotelsByID/999")).andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("non-numeric id should return 400 (type conversion failure)")
		void nonNumericId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/hotels/getHotelsByID/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(hotelService);
		}
	}

	@Nested
	@DisplayName("POST /api/hotels/insertHotels")
	class InsertHotel {

		@Test
		@DisplayName("valid body should return 200 when hotel inserted")
		void validBody_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("Hotel inserted successfully")).when(hotelService)
					.insertHotelDetails(any(HotelDetails.class));

			mockMvc.perform(post("/api/hotels/insertHotels").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(sampleHotel))).andExpect(status().isOk());

			verify(hotelService).insertHotelDetails(any(HotelDetails.class));
		}

		@Test
		@DisplayName("duplicate hotel should return 409 (DuplicateHotelException)")
		void duplicateHotel_shouldReturn409() throws Exception {
			when(hotelService.insertHotelDetails(any(HotelDetails.class)))
					.thenThrow(new DuplicateHotelException("Hotel already exists"));

			mockMvc.perform(post("/api/hotels/insertHotels").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(sampleHotel))).andExpect(status().isConflict());
		}

		@Test
		@DisplayName("missing request body should return 400")
		void missingBody_shouldReturn400() throws Exception {
			mockMvc.perform(post("/api/hotels/insertHotels").contentType(MediaType.APPLICATION_JSON))
					.andExpect(status().isBadRequest());

			verifyNoInteractions(hotelService);
		}

		@Test
		@DisplayName("wrong content-type should return 415")
		void wrongContentType_shouldReturn415() throws Exception {
			mockMvc.perform(post("/api/hotels/insertHotels").contentType(MediaType.TEXT_PLAIN)
					.content("Grand Palace, New York")).andExpect(status().isUnsupportedMediaType());

			verifyNoInteractions(hotelService);
		}
	}

	@Nested
	@DisplayName("PUT /api/hotels/updateHotel/{id}")
	class UpdateHotel {

		@Test
		@DisplayName("valid id + description should return 200")
		void validUpdate_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("Hotel updated")).when(hotelService)
					.updateDescriptionByUsingId("Updated description", 1);

			mockMvc.perform(put("/api/hotels/updateHotel/1").param("description", "Updated description"))
					.andExpect(status().isOk());

			verify(hotelService).updateDescriptionByUsingId("Updated description", 1);
		}

		@Test
		@DisplayName("non-existent hotel update should return 404 (HotelUpdateFailedException)")
		void nonExistentHotel_shouldReturn404() throws Exception {
			when(hotelService.updateDescriptionByUsingId(anyString(), eq(999)))
					.thenThrow(new HotelUpdateFailedException("Hotel not found for update"));

			mockMvc.perform(put("/api/hotels/updateHotel/999").param("description", "New desc"))
					.andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("missing description param should return 400")
		void missingDescriptionParam_shouldReturn400() throws Exception {
			mockMvc.perform(put("/api/hotels/updateHotel/1")).andExpect(status().isBadRequest());

			verifyNoInteractions(hotelService);
		}

		@Test
		@DisplayName("non-numeric id should return 400")
		void nonNumericId_shouldReturn400() throws Exception {
			mockMvc.perform(put("/api/hotels/updateHotel/xyz").param("description", "desc"))
					.andExpect(status().isBadRequest());

			verifyNoInteractions(hotelService);
		}
	}

	@Nested
	@DisplayName("DELETE /api/hotels/deleteHotelByID/{id}")
	class DeleteHotel {

		@Test
		@DisplayName("existing id should return 200")
		void existingId_shouldReturn200() throws Exception {
			mockMvc.perform(delete("/api/hotels/deleteHotelByID/1")).andExpect(status().isOk());
		}

		@Test
		@DisplayName("non-numeric id should return 400")
		void nonNumericId_shouldReturn400() throws Exception {
			mockMvc.perform(delete("/api/hotels/deleteHotelByID/abc")).andExpect(status().isBadRequest());
		}
	}

	@Nested
	@DisplayName("GET /api/hotels/getHotel/{id}/amenities")
	class GetAmenitiesOfHotel {

		@Test
		@DisplayName("valid id should return 200 with amenity list")
		void validId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("amenities of hotel 1")).when(hotelAmenityService).getAmenitiesByHotelId(1, 0,
					10);

			mockMvc.perform(get("/api/hotels/getHotel/1/amenities")).andExpect(status().isOk());

			verify(hotelAmenityService).getAmenitiesByHotelId(1, 0, 10);
		}

		@Test
		@DisplayName("non-existent hotel id should return 404")
		void nonExistentHotelId_shouldReturn404() throws Exception {
			when(hotelAmenityService.getAmenitiesByHotelId(999, 0, 10))
					.thenThrow(new HotelNotFoundException("Hotel 999 not found"));

			mockMvc.perform(get("/api/hotels/getHotel/999/amenities")).andExpect(status().isNotFound());
		}
	}

	@Nested
	@DisplayName("GET /api/hotels/getHotelByLocation/{location}/")
	class GetHotelByLocation {

		@Test
		@DisplayName("valid location should return 200 with hotels")
		void validLocation_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("hotels in New York")).when(hotelService).getHotelByLocation("New York", 0, 10);

			mockMvc.perform(get("/api/hotels/getHotelByLocation/New York/")).andExpect(status().isOk());

			verify(hotelService).getHotelByLocation("New York", 0, 10);
		}

		@Test
		@DisplayName("unknown location should return 404 (NoHotelsFoundException)")
		void unknownLocation_shouldReturn404() throws Exception {
			when(hotelService.getHotelByLocation(eq("Atlantis"), anyInt(), anyInt()))
					.thenThrow(new NoHotelsFoundException("No hotels in Atlantis"));

			mockMvc.perform(get("/api/hotels/getHotelByLocation/Atlantis/")).andExpect(status().isNotFound());
		}
	}

	@Nested
	@DisplayName("GET /api/hotels/getAmenityByHotelId/{id}")
	class GetHotelsByAmenity {

		@Test
		@DisplayName("valid amenity id should return 200 with hotel list")
		void validAmenityId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("hotels with amenity 2")).when(hotelAmenityService).getHotelsByAmenityId(2, 0,
					10);

			mockMvc.perform(get("/api/hotels/getAmenityByHotelId/2")).andExpect(status().isOk());

			verify(hotelAmenityService).getHotelsByAmenityId(2, 0, 10);
		}

		@Test
		@DisplayName("non-numeric amenity id should return 400")
		void nonNumericAmenityId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/hotels/getAmenityByHotelId/xyz")).andExpect(status().isBadRequest());

			verifyNoInteractions(hotelAmenityService);
		}
	}

	@Nested
	@DisplayName("GET /api/hotels/searchByName")
	class SearchHotelsByName {

		@Test
		@DisplayName("matching name should return 200 with hotels")
		void matchingName_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("hotels matching Grand")).when(hotelService).searchHotelsByName("Grand", 0, 10);

			mockMvc.perform(get("/api/hotels/searchByName").param("name", "Grand")).andExpect(status().isOk());

			verify(hotelService).searchHotelsByName("Grand", 0, 10);
		}

		@Test
		@DisplayName("missing name param should return 400")
		void missingNameParam_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/hotels/searchByName")).andExpect(status().isBadRequest());

			verifyNoInteractions(hotelService);
		}

		@Test
		@DisplayName("no match should return 404 (NoHotelsFoundException)")
		void noMatch_shouldReturn404() throws Exception {
			when(hotelService.searchHotelsByName(eq("Xyz"), anyInt(), anyInt()))
					.thenThrow(new NoHotelsFoundException("No hotels found with that name"));

			mockMvc.perform(get("/api/hotels/searchByName").param("name", "Xyz")).andExpect(status().isNotFound());
		}
	}
}
