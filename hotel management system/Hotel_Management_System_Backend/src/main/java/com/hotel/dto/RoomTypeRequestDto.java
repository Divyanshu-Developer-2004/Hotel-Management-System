package com.hotel.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoomTypeRequestDto {

    private String type_name;
    private String description;
    private int max_occupancy;
    private BigDecimal price_per_night;
}