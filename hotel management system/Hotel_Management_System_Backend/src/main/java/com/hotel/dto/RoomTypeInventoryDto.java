package com.hotel.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoomTypeInventoryDto {
    private String typeName;
    private long totalRooms;
    private long availableRooms;
    private BigDecimal pricePerNight;
}
