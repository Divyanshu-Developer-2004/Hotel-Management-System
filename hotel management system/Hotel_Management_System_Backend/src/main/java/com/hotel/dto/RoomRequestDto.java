package com.hotel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoomRequestDto {

    private int room_number;
    @JsonProperty("is_available") 
    private boolean is_available;
    private int roomTypeId;
}