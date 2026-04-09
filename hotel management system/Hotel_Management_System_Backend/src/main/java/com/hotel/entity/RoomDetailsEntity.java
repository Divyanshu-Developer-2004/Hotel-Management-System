package com.hotel.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "room")
@AllArgsConstructor
@NoArgsConstructor
public class RoomDetailsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int room_id;

    @Column(nullable = false)
    private int room_number;

    @Column(nullable = false)
    @JsonProperty("is_available")  
    private boolean is_available;

    @ManyToOne
    @JoinColumn(name = "room_type_id")
    private RoomTypeDetailsEntity roomType;
}

/*The is_available field is missing from JSON response because 
Lombok generates isIs_available() getter for boolean fields starting 
with is_ which Jackson can't serialize properly. */