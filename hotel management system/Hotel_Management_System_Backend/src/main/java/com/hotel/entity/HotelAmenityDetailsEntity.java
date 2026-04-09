package com.hotel.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "hotelamenity")
@AllArgsConstructor
@NoArgsConstructor
public class HotelAmenityDetailsEntity {
    @EmbeddedId
    private HotelAmenityEmbeddable id;
 
    @ManyToOne
    @MapsId("hotel_id")
    @JoinColumn(name = "hotel_id")
    private HotelDetailsEntity hotel;
 
    @ManyToOne
    @MapsId("amenity_id")
    @JoinColumn(name = "amenity_id")
    private AmenityDetailsEntity amenity;

}
