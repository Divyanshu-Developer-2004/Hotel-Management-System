package com.hotel.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.hotel.entity.ReservationDetailsEntity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Data
public class ReviewDetails {
	
    private int rating;
 
    private String comment;
 
    private LocalDate review_date;

    private int reservationId;
}
