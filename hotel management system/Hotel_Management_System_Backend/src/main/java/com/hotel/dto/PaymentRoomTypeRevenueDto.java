package com.hotel.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentRoomTypeRevenueDto {
    private String roomTypeName;
    private BigDecimal totalRevenue;
}