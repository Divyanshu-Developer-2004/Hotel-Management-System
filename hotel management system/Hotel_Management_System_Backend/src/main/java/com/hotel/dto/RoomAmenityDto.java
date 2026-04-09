package com.hotel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoomAmenityDto {
	private int roomNumber;
	private String amenityName;
	private String amenityDescription;
}
