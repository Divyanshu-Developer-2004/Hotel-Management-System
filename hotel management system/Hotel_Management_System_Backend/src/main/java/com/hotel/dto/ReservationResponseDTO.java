package com.hotel.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ReservationResponseDTO {
	//private int reservation_id;
    private String guest_name;
    private LocalDate check_in_date;
    private LocalDate check_out_date;
    private int room_number;
    private String type_name;
    private BigDecimal price_per_night;
}
