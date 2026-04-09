package com.hotel.controller;

import com.hotel.dto.AmenityDetails;
import com.hotel.dto.AmenityPageResponse;
import com.hotel.exceptions.amenity.AmenityAlreadyExistsException;
import com.hotel.exceptions.amenity.NoAmenitiesFoundException;
import com.hotel.services.AmenityService;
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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AmenityController.class)
class AmenityControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private AmenityService amenityService;

	@Autowired
	private ObjectMapper objectMapper;

	// ── Shared fixtures ───────────────────────────────────────────────────────

	private AmenityDetails sampleAmenity1;
	private AmenityDetails sampleAmenity2;
	private AmenityPageResponse samplePage;

	@BeforeEach
	void setUp() {
		sampleAmenity1 = new AmenityDetails("WiFi", "High-speed wireless internet");
		sampleAmenity2 = new AmenityDetails("Pool", "Outdoor swimming pool");

		samplePage = new AmenityPageResponse(Arrays.asList(sampleAmenity1, sampleAmenity2), 0, // pageNumber
				10, // pageSize
				1, // totalPages
				2L // totalElements
		);
	}

	@Nested
	@DisplayName("GET /api/amenities/getAllAmenities")
	class GetAllAmenities {

		@Test
		@DisplayName("should return 200 with paged amenity list using defaults")
		void shouldReturn200WithPagedList() throws Exception {
			doReturn(ResponseEntity.ok(samplePage)).when(amenityService).getAllAmenityDetails(0, 10);

			mockMvc.perform(get("/api/amenities/getAllAmenities")).andExpect(status().isOk())
					.andExpect(jsonPath("$.content", hasSize(2))).andExpect(jsonPath("$.content[0].name", is("WiFi")))
					.andExpect(jsonPath("$.content[1].name", is("Pool"))).andExpect(jsonPath("$.totalElements", is(2)))
					.andExpect(jsonPath("$.totalPages", is(1)));

			verify(amenityService, times(1)).getAllAmenityDetails(0, 10);
		}

		@Test
		@DisplayName("should forward custom page and size params to service")
		void withCustomPagination_shouldForwardParams() throws Exception {
			AmenityPageResponse customPage = new AmenityPageResponse(Collections.singletonList(sampleAmenity1), 1, 5, 2,
					6L);
			doReturn(ResponseEntity.ok(customPage)).when(amenityService).getAllAmenityDetails(1, 5);

			mockMvc.perform(get("/api/amenities/getAllAmenities").param("page", "1").param("size", "5"))
					.andExpect(status().isOk()).andExpect(jsonPath("$.currentPage", is(1)))
					.andExpect(jsonPath("$.pageSize", is(5)));

			verify(amenityService).getAllAmenityDetails(1, 5);
		}

		@Test
		@DisplayName("should return 404 when no amenities exist (NoAmenitiesFoundException)")
		void whenNoAmenities_shouldReturn404() throws Exception {
			when(amenityService.getAllAmenityDetails(0, 10))
					.thenThrow(new NoAmenitiesFoundException("No amenities found"));

			mockMvc.perform(get("/api/amenities/getAllAmenities")).andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("should still call service with negative page (no Spring-level validation)")
		void withNegativePage_shouldDelegateToService() throws Exception {
			doReturn(ResponseEntity.ok(samplePage)).when(amenityService).getAllAmenityDetails(-1, 10);

			mockMvc.perform(get("/api/amenities/getAllAmenities").param("page", "-1")).andExpect(status().isOk()); // service
																													// is
																													// responsible
																													// for
																													// rejecting
																													// it
		}
	}

	@Nested
	@DisplayName("GET /api/amenities/getAmenitiesByID/{id}")
	class GetAmenitiesByID {

		@Test
		@DisplayName("valid id should return 200 with amenity details")
		void validId_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok(sampleAmenity1)).when(amenityService).getAmenitiesById(1);

			mockMvc.perform(get("/api/amenities/getAmenitiesByID/1")).andExpect(status().isOk())
					.andExpect(jsonPath("$.name", is("WiFi")))
					.andExpect(jsonPath("$.description", is("High-speed wireless internet")));

			verify(amenityService).getAmenitiesById(1);
		}

		@Test
		@DisplayName("non-existent id should return 404 (NoAmenitiesFoundException)")
		void nonExistentId_shouldReturn404() throws Exception {
			when(amenityService.getAmenitiesById(999))
					.thenThrow(new NoAmenitiesFoundException("Amenity not found for id: 999"));

			mockMvc.perform(get("/api/amenities/getAmenitiesByID/999")).andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("non-numeric id should return 400 (type conversion failure)")
		void nonNumericId_shouldReturn400() throws Exception {
			mockMvc.perform(get("/api/amenities/getAmenitiesByID/abc")).andExpect(status().isBadRequest());

			verifyNoInteractions(amenityService);
		}

		@Test
		@DisplayName("id=0 should delegate to service (boundary value)")
		void idZero_shouldDelegateToService() throws Exception {
			when(amenityService.getAmenitiesById(0))
					.thenThrow(new NoAmenitiesFoundException("Amenity id must be positive"));

			mockMvc.perform(get("/api/amenities/getAmenitiesByID/0")).andExpect(status().isNotFound());
		}
	}

	@Nested
	@DisplayName("POST /api/amenities/insertAmenities")
	class InsertAmenities {

		@Test
		@DisplayName("valid body should return 200 with success message")
		void validBody_shouldReturn200() throws Exception {
			doReturn(ResponseEntity.ok("Amenity inserted successfully")).when(amenityService)
					.insertAmenities(any(AmenityDetails.class));

			mockMvc.perform(post("/api/amenities/insertAmenities").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(sampleAmenity1))).andExpect(status().isOk())
					.andExpect(jsonPath("$", is("Amenity inserted successfully")));

			verify(amenityService).insertAmenities(any(AmenityDetails.class));
		}

		@Test
		@DisplayName("duplicate amenity name should return 409 (AmenityAlreadyExistsException)")
		void duplicateName_shouldReturn409() throws Exception {
			when(amenityService.insertAmenities(any(AmenityDetails.class)))
					.thenThrow(new AmenityAlreadyExistsException("Amenity already exists, please enter new amenity"));

			mockMvc.perform(post("/api/amenities/insertAmenities").contentType(MediaType.APPLICATION_JSON)
					.content(objectMapper.writeValueAsString(sampleAmenity1))).andExpect(status().isConflict()); // 409

			verify(amenityService).insertAmenities(any(AmenityDetails.class));
		}

		@Test
		@DisplayName("missing request body should return 400")
		void missingBody_shouldReturn400() throws Exception {
			mockMvc.perform(post("/api/amenities/insertAmenities").contentType(MediaType.APPLICATION_JSON))
					.andExpect(status().isBadRequest());

			verifyNoInteractions(amenityService);
		}

		@Test
		@DisplayName("non-JSON content type should return 415")
		void wrongContentType_shouldReturn415() throws Exception {
			mockMvc.perform(post("/api/amenities/insertAmenities").contentType(MediaType.TEXT_PLAIN)
					.content("WiFi, High-speed wireless internet")).andExpect(status().isUnsupportedMediaType());

			verifyNoInteractions(amenityService);
		}

		@Test
		@DisplayName("malformed JSON body should return 400")
		void malformedJson_shouldReturn400() throws Exception {
			mockMvc.perform(post("/api/amenities/insertAmenities").contentType(MediaType.APPLICATION_JSON)
					.content("{ this is not valid json }")).andExpect(status().isBadRequest());

			verifyNoInteractions(amenityService);
		}
	}

	@Nested
	@DisplayName("GET /api/amenities/getAmenitiesByName/{name}")
	class GetAmenitiesByName {

		@Test
		@DisplayName("known name should return 200 with matching amenity list")
		void validName_shouldReturn200() throws Exception {
			List<AmenityDetails> result = Collections.singletonList(sampleAmenity1);
			doReturn(ResponseEntity.ok(result)).when(amenityService).getAmenitiesByName("WiFi");

			mockMvc.perform(get("/api/amenities/getAmenitiesByName/WiFi")).andExpect(status().isOk())
					.andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].name", is("WiFi")))
					.andExpect(jsonPath("$[0].description", is("High-speed wireless internet")));

			verify(amenityService).getAmenitiesByName("WiFi");
		}

		@Test
		@DisplayName("multiple matches should return full list")
		void multipleMatches_shouldReturnAll() throws Exception {
			AmenityDetails wifi1 = new AmenityDetails("WiFi", "Lobby WiFi");
			AmenityDetails wifi2 = new AmenityDetails("WiFi", "Room WiFi");
			List<AmenityDetails> result = Arrays.asList(wifi1, wifi2);
			doReturn(ResponseEntity.ok(result)).when(amenityService).getAmenitiesByName("WiFi");

			mockMvc.perform(get("/api/amenities/getAmenitiesByName/WiFi")).andExpect(status().isOk())
					.andExpect(jsonPath("$", hasSize(2))).andExpect(jsonPath("$[0].description", is("Lobby WiFi")))
					.andExpect(jsonPath("$[1].description", is("Room WiFi")));
		}

		@Test
		@DisplayName("unknown name should return 404 (NoAmenitiesFoundException)")
		void unknownName_shouldReturn404() throws Exception {
			when(amenityService.getAmenitiesByName("Jacuzzi"))
					.thenThrow(new NoAmenitiesFoundException("No Amenities found by this name"));

			mockMvc.perform(get("/api/amenities/getAmenitiesByName/Jacuzzi")).andExpect(status().isNotFound());

			verify(amenityService).getAmenitiesByName("Jacuzzi");
		}

		@Test
		@DisplayName("single-word name should be forwarded unchanged to service")
		void singleWordName_shouldForwardToService() throws Exception {
			doReturn(ResponseEntity.ok(Collections.emptyList())).when(amenityService).getAmenitiesByName("Parking");

			mockMvc.perform(get("/api/amenities/getAmenitiesByName/Parking")).andExpect(status().isOk());

			verify(amenityService).getAmenitiesByName("Parking");
		}
	}
}