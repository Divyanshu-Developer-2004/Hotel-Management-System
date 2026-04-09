package com.hotel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotelAmenityDetails2 {
    private String name;        // hotel name
    private String location;
    private int amenity_id;

}
