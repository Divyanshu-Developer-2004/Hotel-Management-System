package com.hotel.exceptions.payment;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class PaymentNotFoundException extends RuntimeException {
		private String message;
    }
