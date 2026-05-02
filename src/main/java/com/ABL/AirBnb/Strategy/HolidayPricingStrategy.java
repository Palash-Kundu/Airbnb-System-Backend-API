package com.ABL.AirBnb.Strategy;

import com.ABL.AirBnb.Entity.Inventory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@RequiredArgsConstructor
public class HolidayPricingStrategy implements PricingStrategy{
    private final PricingStrategy wrapper;
    @Override
    public BigDecimal calculatePriceBasedOnStrategy(Inventory inventory) {
        BigDecimal factor = BigDecimal.ONE;
        if(isHoliday(inventory.getDate())){
            factor = BigDecimal.valueOf(1.4);
        }
        return this.wrapper.calculatePriceBasedOnStrategy(inventory).multiply(factor);
    }
    // TODO : Make service call for holiday determination
    public Boolean isHoliday(LocalDate bookingDay){
        return true;
    }
}
