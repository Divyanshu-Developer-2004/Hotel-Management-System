package com.hotel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotelAmenityDetails {
//    private int hotel_id;
    private String name;        // hotel name
    private String location;
 //  private String description; // hotel description
    private int amenity_id;
    private String amenityName;
    private String amenityDescription;
}