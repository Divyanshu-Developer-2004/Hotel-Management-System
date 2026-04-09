package com.hotel.dto;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AmenityDetails {
//	@Id
//	@GeneratedValue(strategy = GenerationType.IDENTITY)
//	private int amenity_id;
	@Column(nullable = false)
	private String name;
	@Column(nullable = false)
	private String description;

}
