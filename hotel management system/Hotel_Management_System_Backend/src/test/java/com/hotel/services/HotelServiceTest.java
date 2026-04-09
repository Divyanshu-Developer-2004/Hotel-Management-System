package com.hotel.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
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

import com.hotel.dao.HotelDao;
import com.hotel.dto.HotelDetails;
import com.hotel.dto.HotelPageResponse;
import com.hotel.entity.HotelDetailsEntity;
import com.hotel.exceptions.hotelservice.DuplicateHotelException;
import com.hotel.exceptions.hotelservice.HotelNotFoundException;
import com.hotel.exceptions.hotelservice.HotelUpdateFailedException;
import com.hotel.exceptions.hotelservice.NoHotelsFoundException;

@ExtendWith(MockitoExtension.class)
class HotelServiceTest {

	@Mock
	private HotelDao hotelDAO;

	@Spy
	private ModelMapper mapper = new ModelMapper();

	@InjectMocks
	private HotelService hotelService;

	@Test
	void getAllHotelDetails_whenNoHotels_throwsHotelNotFoundException() {
		Page<HotelDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(hotelDAO.getAllHotelDetails(any(Pageable.class))).thenReturn(empty);

		HotelNotFoundException ex = assertThrows(HotelNotFoundException.class,
				() -> hotelService.getAllHotelDetails(0, 10));

		assertEquals("No hotels found", ex.getException_Message());
		verify(hotelDAO, times(1)).getAllHotelDetails(any(Pageable.class));
	}

	@Test
	void getAllHotelDetails_whenHotelsExist_returnsOkWithHotelPageResponse() {
		HotelDetailsEntity entity = new HotelDetailsEntity(1, "Grand Hotel", "New York", "Luxury stay");
		Page<HotelDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(hotelDAO.getAllHotelDetails(any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = hotelService.getAllHotelDetails(0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertInstanceOf(HotelPageResponse.class, response.getBody());
		HotelPageResponse body = (HotelPageResponse) response.getBody();
		assertEquals(1, body.getContent().size());
		assertEquals(0, body.getCurrentPage());
		assertEquals(10, body.getPageSize());
		assertEquals(1, body.getTotalPages());
		assertEquals(1L, body.getTotalElements());
		assertEquals("Grand Hotel", body.getContent().get(0).getName());
		verify(hotelDAO, times(1)).getAllHotelDetails(any(Pageable.class));
	}

	@Test
	void getAllHotelDetails_whenRequestedPageBeyondLast_fetchesLastPage() {
		HotelDetailsEntity row = new HotelDetailsEntity(1, "A", "Loc", "Desc");
		when(hotelDAO.getAllHotelDetails(any(Pageable.class))).thenAnswer(invocation -> {
			Pageable p = invocation.getArgument(0);
			if (p.getPageNumber() == 5) {
				return new PageImpl<>(Collections.emptyList(), PageRequest.of(5, 10), 5);
			}
			return new PageImpl<>(List.of(row), PageRequest.of(0, 10), 5);
		});

		ResponseEntity<?> response = hotelService.getAllHotelDetails(5, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		verify(hotelDAO, times(2)).getAllHotelDetails(any(Pageable.class));
		HotelPageResponse body = (HotelPageResponse) response.getBody();
		assertEquals(0, body.getCurrentPage());
		assertEquals(1, body.getContent().size());
	}

	@Test
	void getAllHotelDetails_clampsPageSizeMinimumToOne() {
		HotelDetailsEntity entity = new HotelDetailsEntity(1, "A", "B", "C");
		Page<HotelDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 1), 1);
		when(hotelDAO.getAllHotelDetails(any(Pageable.class))).thenReturn(page);

		hotelService.getAllHotelDetails(0, 0);

		verify(hotelDAO).getAllHotelDetails(argThat(p -> p.getPageSize() == 1));
	}

	@Test
	void insertHotelDetails_whenDuplicate_throwsDuplicateHotelException() {
		HotelDetails dto = new HotelDetails("Grand", "NYC", "Nice");
		when(hotelDAO.existsByNameAndLocation("Grand", "NYC")).thenReturn(true);

		DuplicateHotelException ex = assertThrows(DuplicateHotelException.class,
				() -> hotelService.insertHotelDetails(dto));

		assertEquals("Hotel already exists at this location: NYC", ex.getEx_message());
		verify(hotelDAO, times(1)).existsByNameAndLocation("Grand", "NYC");
		verify(hotelDAO, times(0)).insertHotelDetails(any());
	}

	@Test
	void insertHotelDetails_whenNew_insertsAndReturnsOk() {
		HotelDetails dto = new HotelDetails("New Hotel", "Boston", "Cozy");
		when(hotelDAO.existsByNameAndLocation("New Hotel", "Boston")).thenReturn(false);

		ResponseEntity<?> response = hotelService.insertHotelDetails(dto);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals("Hotel inserted successfully", response.getBody());
		verify(hotelDAO).insertHotelDetails(argThat(e -> "New Hotel".equals(e.getName())
				&& "Boston".equals(e.getLocation()) && "Cozy".equals(e.getDescription())));
	}

	@Test
	void updateDescriptionByUsingId_whenUpdated_returnsOk() {
		when(hotelDAO.updateDescriptionByUsingId("New desc", 7)).thenReturn(1L);

		ResponseEntity<?> response = hotelService.updateDescriptionByUsingId("New desc", 7);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals("Updated Successfully", response.getBody());
		verify(hotelDAO, times(1)).updateDescriptionByUsingId("New desc", 7);
	}

	@Test
	void updateDescriptionByUsingId_whenNoRowUpdated_throwsHotelUpdateFailedException() {
		when(hotelDAO.updateDescriptionByUsingId("x", 99)).thenReturn(0L);

		HotelUpdateFailedException ex = assertThrows(HotelUpdateFailedException.class,
				() -> hotelService.updateDescriptionByUsingId("x", 99));

		assertEquals("Hotel not found with id: 99", ex.getEx_message());
	}

	@Test
	void getHotelById_whenFound_returnsOkWithDto() {
		HotelDetailsEntity entity = new HotelDetailsEntity(3, "Sea View", "Miami", "Beach");
		when(hotelDAO.getHotelById(3)).thenReturn(Optional.of(entity));

		ResponseEntity<?> response = hotelService.getHotelById(3);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertInstanceOf(HotelDetails.class, response.getBody());
		HotelDetails body = (HotelDetails) response.getBody();
		assertEquals("Sea View", body.getName());
		assertEquals("Miami", body.getLocation());
		assertEquals("Beach", body.getDescription());
	}

	@Test
	void getHotelById_whenMissing_throwsNoHotelsFoundException() {
		when(hotelDAO.getHotelById(404)).thenReturn(Optional.empty());

		NoHotelsFoundException ex = assertThrows(NoHotelsFoundException.class,
				() -> hotelService.getHotelById(404));

		assertEquals("Hotel not found with id: 404", ex.getEx_message());
	}

	@Test
	void getHotelByLocation_whenNoHotels_throwsNoHotelsFoundException() {
		Page<HotelDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(hotelDAO.getHotelsByLocationPage(eq("Nowhere"), any(Pageable.class))).thenReturn(empty);

		NoHotelsFoundException ex = assertThrows(NoHotelsFoundException.class,
				() -> hotelService.getHotelByLocation("Nowhere", 0, 10));

		assertEquals("No Hotel Found", ex.getEx_message());
	}

	@Test
	void getHotelByLocation_whenHotelsExist_returnsOkWithHotelPageResponse() {
		HotelDetailsEntity entity = new HotelDetailsEntity(1, "A", "Paris", "Desc");
		Page<HotelDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(hotelDAO.getHotelsByLocationPage(eq("Paris"), any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = hotelService.getHotelByLocation("Paris", 0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		HotelPageResponse body = (HotelPageResponse) response.getBody();
		assertEquals(1, body.getContent().size());
		assertEquals("Paris", body.getContent().get(0).getLocation());
		verify(hotelDAO, times(1)).getHotelsByLocationPage(eq("Paris"), any(Pageable.class));
	}

	@Test
	void getHotelByLocation_whenRequestedPageBeyondLast_fetchesLastPage() {
		HotelDetailsEntity row = new HotelDetailsEntity(1, "A", "Tokyo", "D");
		when(hotelDAO.getHotelsByLocationPage(eq("Tokyo"), any(Pageable.class))).thenAnswer(invocation -> {
			Pageable p = invocation.getArgument(1);
			if (p.getPageNumber() == 3) {
				return new PageImpl<>(Collections.emptyList(), PageRequest.of(3, 10), 3);
			}
			return new PageImpl<>(List.of(row), PageRequest.of(0, 10), 3);
		});

		ResponseEntity<?> response = hotelService.getHotelByLocation("Tokyo", 3, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		verify(hotelDAO, times(2)).getHotelsByLocationPage(eq("Tokyo"), any(Pageable.class));
		HotelPageResponse body = (HotelPageResponse) response.getBody();
		assertEquals(0, body.getCurrentPage());
	}

	@Test
	void getHotelByLocation_clampsPageSizeMinimumToOne() {
		HotelDetailsEntity entity = new HotelDetailsEntity(1, "A", "Berlin", "C");
		Page<HotelDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 1), 1);
		when(hotelDAO.getHotelsByLocationPage(eq("Berlin"), any(Pageable.class))).thenReturn(page);

		hotelService.getHotelByLocation("Berlin", 0, 0);

		verify(hotelDAO).getHotelsByLocationPage(eq("Berlin"), argThat(p -> p.getPageSize() == 1));
	}

	@Test
	void searchHotelsByName_whenNoMatches_throwsNoHotelsFoundException() {
		Page<HotelDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(hotelDAO.searchHotelsByName(eq("UnknownName"), any(Pageable.class))).thenReturn(empty);

		NoHotelsFoundException ex = assertThrows(NoHotelsFoundException.class,
				() -> hotelService.searchHotelsByName("UnknownName", 0, 10));

		assertEquals("No hotels found matching name: UnknownName", ex.getEx_message());
	}

	@Test
	void searchHotelsByName_whenMatchesExist_returnsOkWithHotelPageResponse() {
		HotelDetailsEntity entity = new HotelDetailsEntity(2, "Grand Plaza", "Rome", "Nice");
		Page<HotelDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 5), 1);
		when(hotelDAO.searchHotelsByName(eq("Grand"), any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = hotelService.searchHotelsByName("Grand", 0, 5);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		HotelPageResponse body = (HotelPageResponse) response.getBody();
		assertEquals(1, body.getContent().size());
		assertEquals("Grand Plaza", body.getContent().get(0).getName());
		verify(hotelDAO, times(1)).searchHotelsByName(eq("Grand"), any(Pageable.class));
	}

	@Test
	void searchHotelsByName_whenRequestedPageBeyondLast_fetchesLastPage() {
		HotelDetailsEntity row = new HotelDetailsEntity(1, "Match", "Loc", "D");
		when(hotelDAO.searchHotelsByName(eq("Match"), any(Pageable.class))).thenAnswer(invocation -> {
			Pageable p = invocation.getArgument(1);
			if (p.getPageNumber() == 4) {
				return new PageImpl<>(Collections.emptyList(), PageRequest.of(4, 10), 4);
			}
			return new PageImpl<>(List.of(row), PageRequest.of(0, 10), 4);
		});

		ResponseEntity<?> response = hotelService.searchHotelsByName("Match", 4, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		verify(hotelDAO, times(2)).searchHotelsByName(eq("Match"), any(Pageable.class));
		HotelPageResponse body = (HotelPageResponse) response.getBody();
		assertEquals(0, body.getCurrentPage());
	}

	@Test
	void searchHotelsByName_clampsPageSizeMinimumToOne() {
		HotelDetailsEntity entity = new HotelDetailsEntity(1, "X", "Y", "Z");
		Page<HotelDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 1), 1);
		when(hotelDAO.searchHotelsByName(eq("X"), any(Pageable.class))).thenReturn(page);

		hotelService.searchHotelsByName("X", 0, 0);

		verify(hotelDAO).searchHotelsByName(eq("X"), argThat(p -> p.getPageSize() == 1));
	}
}
