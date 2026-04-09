package com.hotel.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Component;

import com.hotel.entity.ReservationDetailsEntity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Data
public class PaymentDetails {
	
	    private int reservationID;
	   
	   // @Column(nullable = false)
	    private BigDecimal amount;
	 
	   // @Column(nullable = false)
	    private LocalDate payment_date;
	 
	    //@Column(nullable = false)
	    private String payment_status;
	
}
