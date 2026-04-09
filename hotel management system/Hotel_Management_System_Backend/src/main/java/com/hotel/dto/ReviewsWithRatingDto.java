package com.hotel.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReviewsWithRatingDto {
	private int rating;

	private String comment;

	private LocalDate review_date;
}
