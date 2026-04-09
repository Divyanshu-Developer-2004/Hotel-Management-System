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
@Table(name = "roomamenity")
@AllArgsConstructor
@NoArgsConstructor
public class RoomAmenityDetails {
	 
	    @EmbeddedId
	    private RoomAmenityEmbeddable id;
	 
	    @ManyToOne
	    @MapsId("room_id")
	    @JoinColumn(name = "room_id")
	    private RoomDetailsEntity room;
	 
	    @ManyToOne
	    @MapsId("amenity_id")
	    @JoinColumn(name = "amenity_id")
	    private AmenityDetailsEntity amenity;
}