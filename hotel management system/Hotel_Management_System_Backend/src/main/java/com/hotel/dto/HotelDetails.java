package com.hotel.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
//import jakarta.persistence.GeneratedValue;
//import jakarta.persistence.GenerationType;
//import jakarta.persistence.Id;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotelDetails {
//	@Id
//	@GeneratedValue(strategy = GenerationType.IDENTITY)
//	private int hotel_id;
	@Column(nullable = false)
	private String name;
	@Column(nullable = false)
	private String location;
	@Column(nullable = false)
	private String description;

}
