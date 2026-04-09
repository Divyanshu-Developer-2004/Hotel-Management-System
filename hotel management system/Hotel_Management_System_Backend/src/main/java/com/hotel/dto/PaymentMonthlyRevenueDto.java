package com.hotel.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentMonthlyRevenueDto {
    private String month;
    private BigDecimal totalRevenue;
}