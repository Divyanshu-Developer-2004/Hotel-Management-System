package com.hotel.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class RoomTypeDetails {
	//private Integer room_type_id;

	private String type_name;

	private String description;

	private Integer max_occupancy;

	private BigDecimal price_per_night;
}

