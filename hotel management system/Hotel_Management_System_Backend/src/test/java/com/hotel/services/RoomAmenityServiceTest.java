package com.hotel.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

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

import com.hotel.dao.RoomAmenityDao;
import com.hotel.dto.RoomAmenityCountPageResponse;
import com.hotel.dto.RoomAmenityDto;
import com.hotel.dto.RoomAmenityPageResponse;
import com.hotel.dto.RoomWithAmenityDto;
import com.hotel.entity.AmenityDetailsEntity;
import com.hotel.entity.RoomAmenityDetails;
import com.hotel.entity.RoomAmenityEmbeddable;
import com.hotel.entity.RoomDetailsEntity;
import com.hotel.entity.RoomTypeDetailsEntity;
import com.hotel.exceptions.ResourceNotFoundException;
import com.hotel.exceptions.room.InvalidRoomIdException;
import com.hotel.exceptions.roomamenity.AmenityIdNotFoundException;
import com.hotel.exceptions.roomamenity.NoAmenitiesFoundForRoomException;
import com.hotel.exceptions.roomamenity.NoRoomAmenitiesFoundException;
import com.hotel.exceptions.roomamenity.NoRoomsFoundForAmenityException;

@ExtendWith(MockitoExtension.class)
class RoomAmenityServiceTest {

	@Mock
	private RoomAmenityDao roomAmenityDao;

	@InjectMocks
	private RoomAmenityService roomAmenityService;

	private static RoomAmenityDetails sampleJoin() {
		RoomTypeDetailsEntity rt = new RoomTypeDetailsEntity(1, "Deluxe", "Nice", 2, new BigDecimal("199.00"));
		RoomDetailsEntity room = new RoomDetailsEntity(10, 201, true, rt);
		AmenityDetailsEntity amenity = new AmenityDetailsEntity(3, "WiFi", "High speed");
		RoomAmenityEmbeddable id = new RoomAmenityEmbeddable(10, 3);
		return new RoomAmenityDetails(id, room, amenity);
	}

	@Test
	void getAmenitiesByRoomId_whenInvalidRoomId_throwsInvalidRoomIdException() {
		InvalidRoomIdException ex = assertThrows(InvalidRoomIdException.class,
				() -> roomAmenityService.getAmenitiesByRoomId(0, 0, 10));

		assertEquals("Your given room id: 0 is invalid.", ex.getExceptionmsg());
	}

	@Test
	void getAmenitiesByRoomId_whenEmpty_throwsNoAmenitiesFoundForRoomException() {
		Page<RoomAmenityDetails> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(roomAmenityDao.getAmenitiesByRoomId(eq(5), any(Pageable.class))).thenReturn(empty);

		NoAmenitiesFoundForRoomException ex = assertThrows(NoAmenitiesFoundForRoomException.class,
				() -> roomAmenityService.getAmenitiesByRoomId(5, 0, 10));

		assertEquals("No amenities found for room id: 5", ex.getExceptionmsg());
	}

	@Test
	void getAmenitiesByRoomId_whenData_returnsRoomAmenityPageResponse() {
		RoomAmenityDetails entity = sampleJoin();
		Page<RoomAmenityDetails> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(roomAmenityDao.getAmenitiesByRoomId(eq(10), any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = roomAmenityService.getAmenitiesByRoomId(10, 0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		RoomAmenityPageResponse body = (RoomAmenityPageResponse) response.getBody();
		assertEquals(1, body.getContent().size());
		RoomAmenityDto row = body.getContent().get(0);
		assertEquals(201, row.getRoomNumber());
		assertEquals("WiFi", row.getAmenityName());
	}

	@Test
	void getAmenitiesByRoomId_whenPageBeyondLast_refetches() {
		RoomAmenityDetails entity = sampleJoin();
		when(roomAmenityDao.getAmenitiesByRoomId(eq(10), any(Pageable.class))).thenAnswer(invocation -> {
			Pageable p = invocation.getArgument(1);
			if (p.getPageNumber() == 3) {
				return new PageImpl<>(Collections.emptyList(), PageRequest.of(3, 10), 3);
			}
			return new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 3);
		});

		ResponseEntity<?> response = roomAmenityService.getAmenitiesByRoomId(10, 3, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		verify(roomAmenityDao, times(2)).getAmenitiesByRoomId(eq(10), any(Pageable.class));
		assertEquals(0, ((RoomAmenityPageResponse) response.getBody()).getCurrentPage());
	}

	@Test
	void getAllRoomAmenities_whenEmpty_throwsNoRoomAmenitiesFoundException() {
		Page<RoomAmenityDetails> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(roomAmenityDao.getAllRoomAmenities(any(Pageable.class))).thenReturn(empty);

		NoRoomAmenitiesFoundException ex = assertThrows(NoRoomAmenitiesFoundException.class,
				() -> roomAmenityService.getAllRoomAmenities(0, 10));

		assertEquals("No room amenities found in the system.", ex.getExceptionmsg());
	}

	@Test
	void getAllRoomAmenities_whenData_returnsOk() {
		RoomAmenityDetails entity = sampleJoin();
		Page<RoomAmenityDetails> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(roomAmenityDao.getAllRoomAmenities(any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = roomAmenityService.getAllRoomAmenities(0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		assertEquals(1, ((RoomAmenityPageResponse) response.getBody()).getContent().size());
	}

	@Test
	void getRoomUsingAmenityId_whenAmenityMissing_throwsAmenityIdNotFoundException() {
		when(roomAmenityDao.getAmenityById(99)).thenReturn(Optional.empty());

		AmenityIdNotFoundException ex = assertThrows(AmenityIdNotFoundException.class,
				() -> roomAmenityService.getRoomUsingAmenityId(99, 0, 10));

		assertEquals("Amenity id: 99 not found", ex.getExceptionmsg());
	}

	@Test
	void getRoomUsingAmenityId_whenNoRooms_throwsNoRoomsFoundForAmenityException() {
		when(roomAmenityDao.getAmenityById(2)).thenReturn(Optional.of(new AmenityDetailsEntity(2, "Pool", "Indoor")));
		Page<RoomAmenityDetails> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(roomAmenityDao.getRoomUsingSpecificAmenityId(eq(2), any(Pageable.class))).thenReturn(empty);

		NoRoomsFoundForAmenityException ex = assertThrows(NoRoomsFoundForAmenityException.class,
				() -> roomAmenityService.getRoomUsingAmenityId(2, 0, 10));

		assertEquals("No rooms found for amenity id: 2", ex.getExceptionmsg());
	}

	@Test
	void getRoomUsingAmenityId_whenData_returnsList() {
		when(roomAmenityDao.getAmenityById(3)).thenReturn(Optional.of(new AmenityDetailsEntity(3, "Gym", "Fitness")));
		RoomAmenityDetails entity = sampleJoin();
		Page<RoomAmenityDetails> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);
		when(roomAmenityDao.getRoomUsingSpecificAmenityId(eq(3), any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = roomAmenityService.getRoomUsingAmenityId(3, 0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		@SuppressWarnings("unchecked")
		List<RoomWithAmenityDto> body = (List<RoomWithAmenityDto>) response.getBody();
		assertEquals(1, body.size());
		assertEquals("Deluxe", body.get(0).getType_name());
		assertEquals(201, body.get(0).getRoom_number());
		assertEquals(new BigDecimal("199.00"), body.get(0).getPrice_per_night());
	}

	@Test
	void getRoomsWithAmenityCount_whenEmpty_throwsResourceNotFoundException() {
		Page<Object[]> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(roomAmenityDao.findRoomsWithAmenityCountOfEach(any(Pageable.class))).thenReturn(empty);

		ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
				() -> roomAmenityService.getRoomsWithAmenityCount(0, 10));

		assertEquals("No rooms with amenity data found", ex.getExceptionmsg());
	}

	@Test
	void getRoomsWithAmenityCount_whenData_returnsRoomAmenityCountPageResponse() {
		Object[] row = new Object[] { 105, "Suite", 4L };
		List<Object[]> rows = new ArrayList<>();
		rows.add(row);
		Page<Object[]> page = new PageImpl<>(rows, PageRequest.of(0, 10), 1);
		when(roomAmenityDao.findRoomsWithAmenityCountOfEach(any(Pageable.class))).thenReturn(page);

		ResponseEntity<?> response = roomAmenityService.getRoomsWithAmenityCount(0, 10);

		assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.FOUND);
		RoomAmenityCountPageResponse body = (RoomAmenityCountPageResponse) response.getBody();
		assertEquals(105, body.getContent().get(0).getRoomNumber());
		assertEquals("Suite", body.getContent().get(0).getTypeName());
		assertEquals(4L, body.getContent().get(0).getAmenityCount());
	}

	@Test
	void getAmenitiesByRoomId_clampsPageSizeMinimumToOne() {
		RoomAmenityDetails entity = sampleJoin();
		Page<RoomAmenityDetails> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 1), 1);
		when(roomAmenityDao.getAmenitiesByRoomId(eq(10), any(Pageable.class))).thenReturn(page);

		roomAmenityService.getAmenitiesByRoomId(10, 0, 0);

		verify(roomAmenityDao).getAmenitiesByRoomId(eq(10), argThat(p -> p.getPageSize() == 1));
	}
}
