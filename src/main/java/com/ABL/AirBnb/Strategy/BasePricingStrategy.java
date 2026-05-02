package com.ABL.AirBnb.Strategy;

import com.ABL.AirBnb.Entity.Inventory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
@RequiredArgsConstructor
public class BasePricingStrategy implements PricingStrategy{
    @Override
    public BigDecimal calculatePriceBasedOnStrategy(Inventory inventory) {
        return inventory.getRoomId().getBasePrice();
    }
}
