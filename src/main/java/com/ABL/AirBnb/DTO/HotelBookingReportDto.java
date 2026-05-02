package com.ABL.AirBnb.DTO;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class HotelBookingReportDto {
    private BigDecimal totalRevenue;
    private BigDecimal averagePrice;
    private Long bookingCount;
}
