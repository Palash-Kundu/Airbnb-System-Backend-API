package com.ABL.AirBnb.Strategy;

import com.ABL.AirBnb.Entity.Inventory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class OccupancyPricingStrategy implements PricingStrategy{
    private final PricingStrategy wrapper;
    @Override
    public BigDecimal calculatePriceBasedOnStrategy(Inventory inventory) {
        double occupancyRate = (double) (inventory.getBookedCount() / inventory.getTotalCount());
        BigDecimal factor = BigDecimal.ONE;
        if(occupancyRate > 0.8){
            factor = BigDecimal.valueOf(1.5);
        }
        return this.wrapper.calculatePriceBasedOnStrategy(inventory).multiply(factor);
    }
}
