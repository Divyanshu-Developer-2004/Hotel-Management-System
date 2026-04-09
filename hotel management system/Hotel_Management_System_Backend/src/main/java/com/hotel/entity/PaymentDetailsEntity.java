package com.hotel.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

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
@Table(name = "payment")
@AllArgsConstructor
@NoArgsConstructor
public class PaymentDetailsEntity {
	 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int payment_id;
    
    @ManyToOne
    @JoinColumn(name = "reservation_id")
    private ReservationDetailsEntity reservation;
 
    @Column(nullable = false)
    private BigDecimal amount;
 
    @Column(nullable = false)
    private LocalDate payment_date;
 
    @Column(nullable = false)
    private String payment_status;
	

}
