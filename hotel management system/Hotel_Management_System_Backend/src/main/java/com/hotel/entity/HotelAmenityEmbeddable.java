package com.hotel.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotelAmenityEmbeddable {
    @Column(name = "hotel_id")
    private int hotel_id;
 
    @Column(name = "amenity_id")
    private int amenity_id;
}
