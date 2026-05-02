package com.ABL.AirBnb.Service;

import com.ABL.AirBnb.DTO.HotelDto;
import com.ABL.AirBnb.DTO.RoomDto;
import com.ABL.AirBnb.Entity.Auth.User;
import com.ABL.AirBnb.Entity.Hotel;
import com.ABL.AirBnb.Entity.Room;
import com.ABL.AirBnb.Exceptions.ConflictingDataException;
import com.ABL.AirBnb.Exceptions.ResourceNotFoundException;
import com.ABL.AirBnb.Exceptions.UnauthorizedDeniedAccessException;
import com.ABL.AirBnb.Repository.HotelRepository;
import com.ABL.AirBnb.Repository.InventoryRepository;
import com.ABL.AirBnb.Repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomService implements  IRoomService{
    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final InventoryRepository inventoryRepository;
    private final ModelMapper modelMapper;

    @Override
    public RoomDto createNewRoom(RoomDto roomDto,Long hotelId) {
        log.info("Attempting to create new room in hotel id : "+hotelId);
        Hotel hotel = this.hotelRepository.findById(hotelId).orElseThrow(()->
                new ResourceNotFoundException("Room creation failed because No hotel found with id :"+hotelId));
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(!hotel.getOwner().equals(user)){
            throw new UnauthorizedDeniedAccessException("Hotel ownership does not lie with user with id "+user.getId());
        }
        List<Room> roomList = this.roomRepository.findByTypeAndHotelId(roomDto.getType(),hotel);
        if(!roomList.isEmpty()) throw new ConflictingDataException("Similar rooms are already present in hotel with id : "+hotelId);
        Room room = this.modelMapper.map(roomDto,Room.class);
        room.setHotelId(hotel);
        room = this.roomRepository.save(room);
        log.info("New Room created in hotel id : "+hotelId);
        return this.modelMapper.map(room,RoomDto.class);
    }

    @Override
    public RoomDto getRoomById(Long roomId) {
        Room room = this.roomRepository.findById(roomId).orElseThrow(()->
                new ResourceNotFoundException("No room found with id : "+roomId));
        return this.modelMapper.map(room,RoomDto.class);

    }

    @Override
    public List<RoomDto> getAllRoomsInHotel(Long hotelId) {
        Hotel hotel = this.hotelRepository.findById(hotelId).orElseThrow(()->
                new ResourceNotFoundException("No hotel found with id : "+hotelId));
        return hotel.getRoomList()
                .stream()
                .map(room -> this.modelMapper.map(room,RoomDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Boolean deletedRoomById(Long roomId) {
        Room room = this.roomRepository.findById(roomId).orElseThrow(()-> new ResourceNotFoundException("No room present with id : "+roomId));
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(!room.getHotelId().getOwner().equals(user)){
            throw new UnauthorizedDeniedAccessException("Hotel ownership does not lie with user with id "+user.getId());
        }
        LocalDate today = LocalDate.now();
        this.inventoryRepository.deleteByRoomId(room);
        this.roomRepository.deleteById(roomId);
        return true;
    }
}
