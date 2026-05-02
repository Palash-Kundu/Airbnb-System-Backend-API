package com.ABL.AirBnb.DTO;

import com.ABL.AirBnb.Entity.Hotel;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HotelPriceDto {
    private Hotel hotel;
    private Double averagePrice;


}
