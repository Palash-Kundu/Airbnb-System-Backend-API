package com.ABL.AirBnb.Service;

import com.ABL.AirBnb.DTO.HotelDto;
import com.ABL.AirBnb.DTO.HotelSearchDto;
import com.ABL.AirBnb.DTO.InventoryDto;
import com.ABL.AirBnb.Entity.Room;
import org.springframework.data.domain.Page;

import java.time.LocalDate;

public interface IInventoryService {
    void createInventoryForNextOneYear(Room room);
    void deleteInventory(Room room);

    Page<?> searchHotel(HotelSearchDto hotelSearchDto);
}
