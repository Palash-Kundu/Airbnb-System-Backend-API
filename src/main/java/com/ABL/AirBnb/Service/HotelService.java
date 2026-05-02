package com.ABL.AirBnb.Service;

import com.ABL.AirBnb.DTO.HotelDto;
import com.ABL.AirBnb.DTO.HotelInfoDto;
import com.ABL.AirBnb.DTO.RoomDto;
import com.ABL.AirBnb.Entity.Auth.User;
import com.ABL.AirBnb.Entity.Enums.Role;
import com.ABL.AirBnb.Entity.Hotel;
import com.ABL.AirBnb.Entity.Room;
import com.ABL.AirBnb.Exceptions.ConflictingDataException;
import com.ABL.AirBnb.Exceptions.ResourceNotFoundException;
import com.ABL.AirBnb.Exceptions.StateMismatchException;
import com.ABL.AirBnb.Exceptions.UnauthorizedDeniedAccessException;
import com.ABL.AirBnb.Repository.HotelRepository;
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

import static com.ABL.AirBnb.Utility.UtilClasses.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class HotelService implements IHotelService{
    private final HotelRepository hotelRepository;
    private final InventoryService inventoryService;
    private final RoomRepository roomRepository;
    private final ModelMapper modelMapper;
    @Override
    public HotelDto createNewHotel(HotelDto hotelDto) {
        log.info("Attempting to create new hotel record");
        if(!getCurrentUser().getRoleSet().contains(Role.ADMIN)){
            throw new UnauthorizedDeniedAccessException("Hotel addition is allowed for Admins only");
        }
        Hotel newHotel = this.modelMapper.map(hotelDto,Hotel.class);
        if(this.hotelRepository.existsByName(hotelDto.getName())
                || this.hotelRepository.existsByHotelContactInfoEmail(hotelDto.getHotelContactInfo().getEmail())){
            throw new ConflictingDataException("Hotel with similar details already exists");
        }
        newHotel.setDeletedFlag(DELETED_FLAG_N);
        newHotel.setIsActive(false);
        newHotel.setOwner(getCurrentUser());
        Hotel savedHotel = this.hotelRepository.save(newHotel);
        log.info("New Hotel Record Created with id : "+savedHotel.getId());
        return this.modelMapper.map(savedHotel,HotelDto.class);
    }

    @Override
    public HotelDto getHotelById(Long id) {
        log.info("Fetching Hotel Details with id : "+id);
        Hotel hotel = this.hotelRepository.findById(id).orElseThrow(()->
                new ResourceNotFoundException("No Hotel Found with id : "+id));
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(!hotel.getOwner().equals(user)){
            throw new UnauthorizedDeniedAccessException("Hotel ownership does not lie with user with id "+user.getId());
        }
        return this.modelMapper.map(hotel,HotelDto.class);
    }

    @Override
    public HotelDto updateById(Long id, HotelDto hotel) {
        if(!this.hotelRepository.existsById(id)) {
            throw new ResourceNotFoundException("No Hotel Found with id : "+id);
        }
        else{
            Hotel existingHotel = this.hotelRepository.findById(id).get();
            User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if(!existingHotel.getOwner().equals(user)){
                throw new UnauthorizedDeniedAccessException("Hotel ownership does not lie with user with id "+user.getId());
            }
            if(id != hotel.getId() && id != null) throw new ResourceNotFoundException("Invalid Id in input body");
            Hotel updatedHotel = this.modelMapper.map(hotel,Hotel.class);
            this.modelMapper.map(updatedHotel,existingHotel);
            existingHotel.setId(id);
            existingHotel.setIsActive(false);
            existingHotel.setDeletedFlag(DELETED_FLAG_N);
            Hotel hotelAfterUpdate = this.hotelRepository.save(existingHotel);
            return this.modelMapper.map(hotelAfterUpdate,HotelDto.class);
        }
    }

    @Override
    @Transactional
    public Boolean deleteById(Long id) {
        Hotel hotel = this.hotelRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("No Hotel Found with id : "+id));
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(!hotel.getOwner().equals(user)){
            throw new UnauthorizedDeniedAccessException("Hotel ownership does not lie with user with id "+user.getId());
        }

        //TO DO : Delete the future dated inventories
        LocalDate today = LocalDate.now();
        for(Room room : hotel.getRoomList()) {
            this.inventoryService.deleteInventory(room);
            log.info("Inventory deleted for Room with id : "+room.getId());
            this.roomRepository.deleteById(room.getId());
            log.info("Deleted Room with  Id : "+room.getId()+
                    " before deleting linked hotel with id : "+hotel.getId());
        }
        log.info("Inventory deleted for Hotel with id : "+id);
        this.hotelRepository.deleteById(id);
        log.info("Deleted Hotel with id : "+id);
        return true;
    }

    @Override
    public Boolean deleteRecordById(Long id) {
        Hotel hotel = this.hotelRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("No Hotel Found with id : "+id));
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(!hotel.getOwner().equals(user)){
            throw new UnauthorizedDeniedAccessException("Hotel ownership does not lie with user with id "+user.getId());
        }
        hotel.setDeletedFlag(DELETED_FLAG_Y);
        Hotel hotelUpdated = this.hotelRepository.save(hotel);
        return hotelUpdated != null ? true : false;
    }

    @Override
    @Transactional
    public HotelDto activeHotel(Long id) {
        Hotel hotel = this.hotelRepository.findById(id).
                orElseThrow(()->new ResourceNotFoundException("No Hotel Found with id : "+id));
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(!hotel.getOwner().equals(user)){
            throw new UnauthorizedDeniedAccessException("Hotel ownership does not lie with user with id "+user.getId());
        }
        if(hotel.getIsActive() == null || hotel.getIsActive() == false) {
            hotel.setIsActive(true);
        }
        else{
            throw new StateMismatchException("Hotel record with id "+id+" is already active");
        }
        //TO DO : Create inventory of next one year for all the rooms of the activated hotel
        for(Room room:hotel.getRoomList()){
            this.inventoryService.createInventoryForNextOneYear(room);
        }
        HotelDto activatedHotel = this.modelMapper.map(this.hotelRepository.save(hotel),HotelDto.class);
        return activatedHotel;
    }

    @Override
    public HotelInfoDto getHotelInfo(Long hotelId) {
        Hotel hotel = this.hotelRepository.findById(hotelId).orElseThrow(()->
                        new ResourceNotFoundException("No hotels found with id : "+hotelId));
        List<RoomDto> rooms = hotel.getRoomList().stream()
                                                 .map(room -> this.modelMapper.map(room, RoomDto.class))
                                                 .collect(Collectors.toList());
        HotelInfoDto hotelInfoDto = HotelInfoDto.builder().hotel(this.modelMapper.map(hotel,HotelDto.class))
                                                        .rooms(rooms)
                                                        .build();
        return hotelInfoDto;


    }

    @Override
    public List<HotelDto> getAllHotels() {
        User user = getCurrentUser();
        List<Hotel> hotelList = this.hotelRepository.findByOwner(user);
        return hotelList.stream()
                .map(hotel -> this.modelMapper.map(hotel,HotelDto.class))
                .collect(Collectors.toList());
    }


}
