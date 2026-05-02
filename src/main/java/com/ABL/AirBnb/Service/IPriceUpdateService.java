package com.ABL.AirBnb.Service;

import com.ABL.AirBnb.Entity.Hotel;
import com.ABL.AirBnb.Entity.Inventory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IPriceUpdateService {
    void updatedPrices();

    void updateHotelMinPrice(Hotel hotel, List<Inventory> inventoryList, LocalDate startDate, LocalDate endDate);
    BigDecimal calculateTotalPriceOfBooking(List<Inventory> inventoryList);
}
