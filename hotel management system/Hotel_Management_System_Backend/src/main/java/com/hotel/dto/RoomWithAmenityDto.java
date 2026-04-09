package com.hotel.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor
@NoArgsConstructor
public class RoomWithAmenityDto {
    private int room_number;
    private String type_name; //room type
    private BigDecimal price_per_night;
    private String amenityName;
}