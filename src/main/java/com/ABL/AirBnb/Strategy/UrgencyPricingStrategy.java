package com.ABL.AirBnb.Strategy;

import com.ABL.AirBnb.Entity.Inventory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@RequiredArgsConstructor
public class UrgencyPricingStrategy implements PricingStrategy{
    private final PricingStrategy wrapper;
    @Override
    public BigDecimal calculatePriceBasedOnStrategy(Inventory inventory) {
        LocalDate today = LocalDate.now();
        BigDecimal factor = BigDecimal.ONE;
        if(inventory.getDate().isBefore(today.plusDays(7))
                && inventory.getDate().isAfter(today)){
            factor = BigDecimal.valueOf(1.68);
        }
        return this.wrapper.calculatePriceBasedOnStrategy(inventory).multiply(factor);
    }
}
