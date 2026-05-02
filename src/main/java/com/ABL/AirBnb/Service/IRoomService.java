package com.ABL.AirBnb.Service;

import com.ABL.AirBnb.DTO.HotelDto;
import com.ABL.AirBnb.DTO.RoomDto;

import java.util.List;

public interface IRoomService {
    RoomDto createNewRoom(RoomDto roomDto, Long hotelId);
    RoomDto getRoomById(Long roomId);
    List<RoomDto> getAllRoomsInHotel(Long hotelId);
    Boolean deletedRoomById(Long roomId);

}
