package com.hotel.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewPageResponse {

	private List<ReviewDetails> content;
	/** Zero-based index of the page returned (may differ from the requested page if it was out of range). */
	private int currentPage;
	private int pageSize;
	private int totalPages;
	private long totalElements;
}
