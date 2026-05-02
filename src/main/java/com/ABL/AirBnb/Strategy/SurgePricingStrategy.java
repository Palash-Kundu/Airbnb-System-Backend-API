package com.ABL.AirBnb.Strategy;

import com.ABL.AirBnb.Entity.Inventory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class SurgePricingStrategy implements PricingStrategy{
    private final PricingStrategy wrapper;
    @Override
    public BigDecimal calculatePriceBasedOnStrategy(Inventory inventory) {
        BigDecimal surgeFactor = inventory.getSurgeFactor();
        return wrapper.calculatePriceBasedOnStrategy(inventory).multiply(surgeFactor) ;
    }
}
