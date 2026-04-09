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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.hotel.dao.HotelAmenityDao;
import com.hotel.dto.HotelAmenityDetails;
import com.hotel.dto.HotelAmenityDetails2;
import com.hotel.dto.HotelAmenityPageResponse;
import com.hotel.dto.HotelsByAmenityPageResponse;
import com.hotel.entity.AmenityDetailsEntity;
import com.hotel.entity.HotelAmenityDetailsEntity;
import com.hotel.entity.HotelAmenityEmbeddable;
import com.hotel.entity.HotelDetailsEntity;
import com.hotel.exceptions.amenity.NoAmenitiesFoundException;
import com.hotel.exceptions.hotelservice.NoHotelsFoundException;

@ExtendWith(MockitoExtension.class)
class HotelAmenityServiceTest {

	@Mock
	private HotelAmenityDao hotelAmenityDao;

	@InjectMocks
	private HotelAmenityService hotelAmenityService;

	private static HotelAmenityDetailsEntity sampleJoinEntity() {
		HotelDetailsEntity hotel = new HotelDetailsEntity(10, "Grand", "NYC", "Luxury");
		AmenityDetailsEntity amenity = new AmenityDetailsEntity(2, "Pool", "Outdoor pool");
		HotelAmenityEmbeddable id = new HotelAmenityEmbeddable(10, 2);
		return new HotelAmenityDetailsEntity(id, hotel, amenity);
	}

	@Test
	void getAmenitiesByHotelId_whenNoRows_throwsNoHotelsFoundException() {
		Page<HotelAmenityDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(hotelAmenityDao.getAmenitiesByHotelIdPage(eq(7), any(Pageable.class))).thenReturn(empty);

		NoHotelsFoundException ex = assertThrows(NoHotelsFoundException.class,
				() -> hotelAmenityService.getAmenitiesByHotelId(7, 0, 10));

		assertEquals("No hotel found for id: 7", ex.getEx_message());
		verify(hotelAmenityDao, times(1)).getAmenitiesByHotelIdPage(eq(7), any(Pageable.class));
	}

	@Test
	void getAmenitiesByHotelId_whenRowsExist_returnsOkWithHotelAmenityPageResponse() {
		HotelAmenityDetailsEntity entity = sampleJoinEntity();
		Page<HotelAmenityDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(hotelAmenityDao.getAmenitiesByHotelIdPage(eq(10), any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = hotelAmenityService.getAmenitiesByHotelId(10, 0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertInstanceOf(HotelAmenityPageResponse.class, response.getBody());
		HotelAmenityPageResponse body = (HotelAmenityPageResponse) response.getBody();
		assertEquals(1, body.getContent().size());
		HotelAmenityDetails row = body.getContent().get(0);
		assertEquals("Grand", row.getName());
		assertEquals("NYC", row.getLocation());
		assertEquals(2, row.getAmenity_id());
		assertEquals("Pool", row.getAmenityName());
		assertEquals("Outdoor pool", row.getAmenityDescription());
		verify(hotelAmenityDao, times(1)).getAmenitiesByHotelIdPage(eq(10), any(Pageable.class));
	}

	@Test
	void getAmenitiesByHotelId_whenRequestedPageBeyondLast_fetchesLastPage() {
		HotelAmenityDetailsEntity entity = sampleJoinEntity();
		when(hotelAmenityDao.getAmenitiesByHotelIdPage(eq(10), any(Pageable.class))).thenAnswer(invocation -> {
			Pageable p = invocation.getArgument(1);
			if (p.getPageNumber() == 2) {
				return new PageImpl<>(Collections.emptyList(), PageRequest.of(2, 10), 2);
			}
			return new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 2);
		});

		ResponseEntity<?> response = hotelAmenityService.getAmenitiesByHotelId(10, 2, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		verify(hotelAmenityDao, times(2)).getAmenitiesByHotelIdPage(eq(10), any(Pageable.class));
		HotelAmenityPageResponse body = (HotelAmenityPageResponse) response.getBody();
		assertEquals(0, body.getCurrentPage());
		assertEquals(1, body.getContent().size());
	}

	@Test
	void getAmenitiesByHotelId_clampsPageSizeMinimumToOne() {
		HotelAmenityDetailsEntity entity = sampleJoinEntity();
		Page<HotelAmenityDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 1), 1);
		when(hotelAmenityDao.getAmenitiesByHotelIdPage(eq(10), any(Pageable.class))).thenReturn(page);

		hotelAmenityService.getAmenitiesByHotelId(10, 0, 0);

		verify(hotelAmenityDao).getAmenitiesByHotelIdPage(eq(10), argThat(p -> p.getPageSize() == 1));
	}

	@Test
	void getHotelsByAmenityId_whenNoRows_throwsNoAmenitiesFoundException() {
		Page<HotelAmenityDetailsEntity> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(hotelAmenityDao.getHotelsByAmenityIdPage(eq(99), any(Pageable.class))).thenReturn(empty);

		NoAmenitiesFoundException ex = assertThrows(NoAmenitiesFoundException.class,
				() -> hotelAmenityService.getHotelsByAmenityId(99, 0, 10));

		assertEquals("No Amenity id found", ex.getExceptionmsg());
		verify(hotelAmenityDao, times(1)).getHotelsByAmenityIdPage(eq(99), any(Pageable.class));
	}

	@Test
	void getHotelsByAmenityId_whenRowsExist_returnsOkWithHotelsByAmenityPageResponse() {
		HotelAmenityDetailsEntity entity = sampleJoinEntity();
		Page<HotelAmenityDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(hotelAmenityDao.getHotelsByAmenityIdPage(eq(2), any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = hotelAmenityService.getHotelsByAmenityId(2, 0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertInstanceOf(HotelsByAmenityPageResponse.class, response.getBody());
		HotelsByAmenityPageResponse body = (HotelsByAmenityPageResponse) response.getBody();
		assertEquals(1, body.getContent().size());
		HotelAmenityDetails2 row = body.getContent().get(0);
		assertEquals("Grand", row.getName());
		assertEquals("NYC", row.getLocation());
		assertEquals(2, row.getAmenity_id());
		verify(hotelAmenityDao, times(1)).getHotelsByAmenityIdPage(eq(2), any(Pageable.class));
	}

	@Test
	void getHotelsByAmenityId_whenRequestedPageBeyondLast_fetchesLastPage() {
		HotelAmenityDetailsEntity entity = sampleJoinEntity();
		when(hotelAmenityDao.getHotelsByAmenityIdPage(eq(2), any(Pageable.class))).thenAnswer(invocation -> {
			Pageable p = invocation.getArgument(1);
			if (p.getPageNumber() == 3) {
				return new PageImpl<>(Collections.emptyList(), PageRequest.of(3, 10), 3);
			}
			return new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 3);
		});

		ResponseEntity<?> response = hotelAmenityService.getHotelsByAmenityId(2, 3, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		verify(hotelAmenityDao, times(2)).getHotelsByAmenityIdPage(eq(2), any(Pageable.class));
		HotelsByAmenityPageResponse body = (HotelsByAmenityPageResponse) response.getBody();
		assertEquals(0, body.getCurrentPage());
	}

	@Test
	void getHotelsByAmenityId_clampsPageSizeMinimumToOne() {
		HotelAmenityDetailsEntity entity = sampleJoinEntity();
		Page<HotelAmenityDetailsEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 1), 1);
		when(hotelAmenityDao.getHotelsByAmenityIdPage(eq(2), any(Pageable.class))).thenReturn(page);

		hotelAmenityService.getHotelsByAmenityId(2, 0, 0);

		verify(hotelAmenityDao).getHotelsByAmenityIdPage(eq(2), argThat(p -> p.getPageSize() == 1));
	}
}
