package com.hotel.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HotelsByAmenityPageResponse {

	private List<HotelAmenityDetails2> content;
	private int currentPage;
	private int pageSize;
	private int totalPages;
	private long totalElements;
}
