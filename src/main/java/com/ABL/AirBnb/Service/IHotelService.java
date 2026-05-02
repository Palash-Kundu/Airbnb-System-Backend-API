package com.ABL.AirBnb.Service;

import com.ABL.AirBnb.DTO.HotelDto;
import com.ABL.AirBnb.DTO.HotelInfoDto;

import java.util.List;

public interface IHotelService {
    HotelDto createNewHotel(HotelDto hotelDto);
    HotelDto getHotelById(Long id);
    HotelDto updateById(Long id,HotelDto hotel);
    Boolean deleteById(Long id);
    Boolean deleteRecordById(Long id);
    HotelDto activeHotel(Long id);
    HotelInfoDto getHotelInfo(Long hotelId);

    List<HotelDto> getAllHotels();
}
