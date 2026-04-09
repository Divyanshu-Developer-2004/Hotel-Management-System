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
public class RoomAmenityEmbeddable {
    @Column(name = "room_id")
    private int room_id;
    @Column(name = "amenity_id")
    private int amenity_id;

}