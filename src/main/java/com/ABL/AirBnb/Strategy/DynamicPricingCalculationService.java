package com.ABL.AirBnb.Strategy;

import com.ABL.AirBnb.Entity.Inventory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class DynamicPricingCalculationService {
    public BigDecimal calculateDynamicPricing(Inventory inventory){
        PricingStrategy strategy = new BasePricingStrategy();
        strategy = new SurgePricingStrategy(strategy);
        strategy = new OccupancyPricingStrategy(strategy);
        strategy = new UrgencyPricingStrategy(strategy);
        strategy = new HolidayPricingStrategy(strategy);
        return strategy.calculatePriceBasedOnStrategy(inventory);
    }
}
