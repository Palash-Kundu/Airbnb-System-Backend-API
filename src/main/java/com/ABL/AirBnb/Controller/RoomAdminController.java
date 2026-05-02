package com.ABL.AirBnb.Controller;

import com.ABL.AirBnb.DTO.HotelDto;
import com.ABL.AirBnb.DTO.RoomDto;
import com.ABL.AirBnb.Entity.Room;
import com.ABL.AirBnb.Exceptions.ResourceNotFoundException;
import com.ABL.AirBnb.Service.RoomService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/hotelAdmin/{hotelId}/room")
@RequiredArgsConstructor
public class RoomAdminController {
    private final RoomService service;
    private final ModelMapper modelMapper;
    @GetMapping("/{roomId}")
    public ResponseEntity<RoomDto> getRoomById(@PathVariable Long hotelId,@PathVariable Long roomId){
        RoomDto room = this.service.getRoomById(roomId);
        return ResponseEntity.ok(room);
    }
    @PostMapping
    public ResponseEntity<RoomDto> createNewRoom(@PathVariable Long hotelId, @RequestBody RoomDto room){
        RoomDto  roomAdded = this.service.createNewRoom(room,hotelId);
        return new ResponseEntity<>(roomAdded, HttpStatus.CREATED);
    }
    @GetMapping
    public ResponseEntity<List<RoomDto>> getAllRoomsOfHotel(@PathVariable Long hotelId){
        List<RoomDto> list = this.service.getAllRoomsInHotel(hotelId);
        if(list.isEmpty()) throw new ResourceNotFoundException("No room details present for hotel with id : "+hotelId);
        return ResponseEntity.ok(list);
    }
    @DeleteMapping("/{roomId}")
    public ResponseEntity<Boolean> deleteRoomById(@PathVariable Long roomId){
        return ResponseEntity.ok(this.service.deletedRoomById(roomId));
    }






}
