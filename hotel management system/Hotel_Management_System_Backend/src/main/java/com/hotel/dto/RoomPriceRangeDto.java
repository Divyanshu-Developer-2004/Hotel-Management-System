package com.hotel.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoomPriceRangeDto {
    private int room_number;
    private String type_name;
    @JsonProperty("price_per_night")
    private BigDecimal price_per_night;
    /** Serialized as "is_available" in JSON */
    @JsonProperty("is_available")
    private boolean available;
}
