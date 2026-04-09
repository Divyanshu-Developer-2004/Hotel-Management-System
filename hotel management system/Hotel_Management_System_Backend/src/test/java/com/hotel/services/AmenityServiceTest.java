package com.hotel.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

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

import com.hotel.dao.AmenityDao;
import com.hotel.dto.AmenityDetails;
import com.hotel.dto.AmenityPageResponse;
import com.hotel.entity.AmenityDetailsEntity;
import com.hotel.exceptions.amenity.AmenityAlreadyExistsException;
import com.hotel.exceptions.amenity.NoAmenitiesFoundException;

@ExtendWith(MockitoExtension.class)
class AmenityServiceTest {

	@Mock
	private AmenityDao amenityDAO;

	@Spy
	private ModelMapper mapper = new ModelMapper();

	@InjectMocks
	private AmenityService amenityService;

	@Test
	void getAllAmenityDetails_whenEmpty_throwsNoAmenitiesFoundException() {
		Page<AmenityDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(amenityDAO.getAllAmenityDetails(any(Pageable.class))).thenReturn(empty);

		NoAmenitiesFoundException ex = assertThrows(NoAmenitiesFoundException.class,
				() -> amenityService.getAllAmenityDetails(0, 10));

		assertEquals("No amenities found", ex.getExceptionmsg());
		verify(amenityDAO, times(1)).getAllAmenityDetails(any(Pageable.class));
	}

	@Test
	void getAllAmenityDetails_whenDataExists_returnsOkWithAmenityPageResponse() {
		AmenityDetailsEntity entity = new AmenityDetailsEntity(1, "WiFi", "Free wireless");
		Page<AmenityDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(amenityDAO.getAllAmenityDetails(any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = amenityService.getAllAmenityDetails(0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertInstanceOf(AmenityPageResponse.class, response.getBody());
		AmenityPageResponse body = (AmenityPageResponse) response.getBody();
		assertEquals(1, body.getContent().size());
		assertEquals(0, body.getCurrentPage());
		assertEquals(10, body.getPageSize());
		assertEquals(1, body.getTotalPages());
		assertEquals(1L, body.getTotalElements());
		assertEquals("WiFi", body.getContent().get(0).getName());
		assertEquals("Free wireless", body.getContent().get(0).getDescription());
		verify(amenityDAO, times(1)).getAllAmenityDetails(any(Pageable.class));
	}

	@Test
	void getAllAmenityDetails_whenRequestedPageBeyondLast_fetchesLastPage() {
		AmenityDetailsEntity row = new AmenityDetailsEntity(1, "Gym", "Fitness");
		when(amenityDAO.getAllAmenityDetails(any(Pageable.class))).thenAnswer(invocation -> {
			Pageable p = invocation.getArgument(0);
			if (p.getPageNumber() == 4) {
				return new PageImpl<>(Collections.emptyList(), PageRequest.of(4, 10), 4);
			}
			return new PageImpl<>(List.of(row), PageRequest.of(0, 10), 4);
		});

		ResponseEntity<?> response = amenityService.getAllAmenityDetails(4, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		verify(amenityDAO, times(2)).getAllAmenityDetails(any(Pageable.class));
		AmenityPageResponse body = (AmenityPageResponse) response.getBody();
		assertEquals(0, body.getCurrentPage());
		assertEquals(1, body.getContent().size());
	}

	@Test
	void getAllAmenityDetails_clampsPageSizeMinimumToOne() {
		AmenityDetailsEntity entity = new AmenityDetailsEntity(1, "A", "B");
		Page<AmenityDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 1), 1);
		when(amenityDAO.getAllAmenityDetails(any(Pageable.class))).thenReturn(page);

		amenityService.getAllAmenityDetails(0, 0);

		verify(amenityDAO).getAllAmenityDetails(argThat(p -> p.getPageSize() == 1));
	}

	@Test
	void insertAmenities_whenNameExists_throwsAmenityAlreadyExistsException() {
		AmenityDetails dto = new AmenityDetails("Pool", "Swim");
		when(amenityDAO.findByName("Pool")).thenReturn(List.of(new AmenityDetailsEntity(1, "Pool", "Swim")));

		AmenityAlreadyExistsException ex = assertThrows(AmenityAlreadyExistsException.class,
				() -> amenityService.insertAmenities(dto));

		assertEquals("Amenity already exists, please enter new amenity", ex.getExceptionmsg());
		verify(amenityDAO, times(0)).insertAmenityDetails(any());
	}

	@Test
	void insertAmenities_whenNew_insertsAndReturnsOk() {
		AmenityDetails dto = new AmenityDetails("Spa", "Relax");
		when(amenityDAO.findByName("Spa")).thenReturn(Collections.emptyList());

		ResponseEntity<?> response = amenityService.insertAmenities(dto);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals("Amenity inserted successfully", response.getBody());
		verify(amenityDAO).insertAmenityDetails(argThat(e -> "Spa".equals(e.getName()) && "Relax".equals(e.getDescription())));
	}

	@Test
	void getAmenitiesById_whenFound_returnsOkWithDto() {
		AmenityDetailsEntity entity = new AmenityDetailsEntity(5, "Bar", "Drinks");
		when(amenityDAO.getAmenitiesById(5)).thenReturn(Optional.of(entity));

		ResponseEntity<?> response = amenityService.getAmenitiesById(5);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertInstanceOf(AmenityDetails.class, response.getBody());
		AmenityDetails body = (AmenityDetails) response.getBody();
		assertEquals("Bar", body.getName());
		assertEquals("Drinks", body.getDescription());
	}

	@Test
	void getAmenitiesById_whenMissing_throwsNoAmenitiesFoundException() {
		when(amenityDAO.getAmenitiesById(404)).thenReturn(Optional.empty());

		NoAmenitiesFoundException ex = assertThrows(NoAmenitiesFoundException.class,
				() -> amenityService.getAmenitiesById(404));

		assertEquals("Amenity not found for id: 404", ex.getExceptionmsg());
	}

	@Test
	void getAmenitiesByName_whenEmpty_throwsNoAmenitiesFoundException() {
		when(amenityDAO.findByName("Unknown")).thenReturn(Collections.emptyList());

		NoAmenitiesFoundException ex = assertThrows(NoAmenitiesFoundException.class,
				() -> amenityService.getAmenitiesByName("Unknown"));

		assertEquals("No Amenities found by this name", ex.getExceptionmsg());
	}

	@Test
	void getAmenitiesByName_whenFound_returnsList() {
		List<AmenityDetailsEntity> entities = List.of(
				new AmenityDetailsEntity(1, "Pool", "Indoor"),
				new AmenityDetailsEntity(2, "Pool", "Outdoor"));
		when(amenityDAO.findByName("Pool")).thenReturn(entities);

		ResponseEntity<?> response = amenityService.getAmenitiesByName("Pool");

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		@SuppressWarnings("unchecked")
		List<AmenityDetails> body = (List<AmenityDetails>) response.getBody();
		assertEquals(2, body.size());
		assertEquals("Indoor", body.get(0).getDescription());
		assertEquals("Outdoor", body.get(1).getDescription());
		verify(amenityDAO, times(1)).findByName("Pool");
	}
}
