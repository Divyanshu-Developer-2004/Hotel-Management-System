package com.hotel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TopRatedRoomTypeDto {
    private String typeName;
    private double averageRating;
    private long reviewCount;
}
