package com.ABL.AirBnb.Strategy;

import com.ABL.AirBnb.Entity.Inventory;

import java.math.BigDecimal;

public interface PricingStrategy {
    BigDecimal calculatePriceBasedOnStrategy(Inventory inventory);
}
