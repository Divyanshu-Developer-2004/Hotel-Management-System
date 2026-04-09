package com.hotel.entity;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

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
@Table(name = "review")
@AllArgsConstructor
@NoArgsConstructor

public class ReviewDetailsEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int review_id;
 
    @Column(nullable = false)
    private int rating;
 
    @Column(nullable = false, columnDefinition = "TEXT")
    private String comment;
 
    @Column(nullable = false)
    private LocalDate review_date;
 
    @ManyToOne
    @JoinColumn(name = "reservation_id")
    private ReservationDetailsEntity reservation;
}
