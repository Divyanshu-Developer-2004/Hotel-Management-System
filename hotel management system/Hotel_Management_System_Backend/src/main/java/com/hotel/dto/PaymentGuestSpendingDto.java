package com.hotel.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class PaymentGuestSpendingDto {
	private String guestEmail;
    private String guestName;
    private BigDecimal totalSpent;
}
