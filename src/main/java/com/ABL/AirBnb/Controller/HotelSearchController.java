package com.ABL.AirBnb.Controller;

import com.ABL.AirBnb.DTO.HotelDto;
import com.ABL.AirBnb.DTO.HotelInfoDto;
import com.ABL.AirBnb.DTO.HotelSearchDto;
import com.ABL.AirBnb.Exceptions.EmptyResultSetException;
import com.ABL.AirBnb.Exceptions.ResourceNotFoundException;
import com.ABL.AirBnb.Service.HotelService;
import com.ABL.AirBnb.Service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.format.datetime.DateFormatter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/hotels")
public class HotelSearchController {
    private final InventoryService inventoryService;
    private final HotelService hotelService;
    private final ModelMapper modelMapper;
    @GetMapping("/search")
    public ResponseEntity<Page<?>> searchHotels(@RequestBody HotelSearchDto hotelSearchDto){
        Page<?> hotelList = this.inventoryService.searchHotel(hotelSearchDto);
        if(hotelList.getContent().isEmpty()) throw new EmptyResultSetException("No matching hotels found in "
                                                                               +hotelSearchDto.getCity()+" between "
                                                                               +hotelSearchDto.getStartDate()+ " and "
                                                                               + hotelSearchDto.getEndDate());
        return ResponseEntity.ok(hotelList);
    }
    @GetMapping("/hotelInfo/{hotelId}")
    public ResponseEntity<HotelInfoDto> getHotelInfo(@PathVariable Long hotelId){
        HotelInfoDto list = this.hotelService.getHotelInfo(hotelId);
        return ResponseEntity.ok(list);
    }

}
