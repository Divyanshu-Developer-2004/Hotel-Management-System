package com.hotel.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "hotel")
@AllArgsConstructor
@NoArgsConstructor
public class HotelDetailsEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int hotel_id;
	@Column(nullable = false)
	private String name;
	@Column(nullable = false)
	private String location;
	@Column(nullable = false)
	private String description;
}
