package com.hotel.dto;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateDateDto {
	private LocalDate check_in_date;
	private LocalDate check_out_date;
}
