package com.hotel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoomAmenityCountDto {
	private int roomNumber;
	private String typeName;
	private long amenityCount;
}
