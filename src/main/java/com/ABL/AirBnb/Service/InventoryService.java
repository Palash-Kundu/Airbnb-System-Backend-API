package com.ABL.AirBnb.Service;

import com.ABL.AirBnb.DTO.HotelDto;
import com.ABL.AirBnb.DTO.HotelPriceDto;
import com.ABL.AirBnb.DTO.HotelSearchDto;
import com.ABL.AirBnb.DTO.InventoryDto;
import com.ABL.AirBnb.Entity.Hotel;
import com.ABL.AirBnb.Entity.HotelMinPrice;
import com.ABL.AirBnb.Entity.Inventory;
import com.ABL.AirBnb.Entity.Room;
import com.ABL.AirBnb.Exceptions.ResourceNotFoundException;
import com.ABL.AirBnb.Repository.HotelMinPriceRepository;
import com.ABL.AirBnb.Repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService implements IInventoryService{
    private final ModelMapper modelMapper;
    private final InventoryRepository repository;
    private final HotelMinPriceRepository hotelMinPriceRepository;
    @Override
    public void createInventoryForNextOneYear(Room room) {
        log.info("Creating Inventory of one year for room id : "+room.getId());
        LocalDate today = LocalDate.now();
        LocalDate endDay = today.plusYears(1);
        for(;today.isBefore(endDay);today = today.plusDays(1) ){
            log.info("today : "+today+ "---- endDay : " + endDay);
            Inventory inventory = Inventory.builder()
                    .id(null)
                    .hotelId(room.getHotelId())
                    .roomId(room)
                    .bookedCount(0)
                    .city(room.getHotelId().getCity())
                    .date(today)
                    .surgeFactor(BigDecimal.ONE)
                    .closed(false)
                    .totalCount(room.getTotalCount())
                    .price(room.getBasePrice())
                    .build();
            this.repository.save(inventory);
            log.info("Inventory Created For Room Id : "+room.getId() +" on date : "+today);

        }
        log.info("Inventory Created For Room Id : "+room.getId());

    }

    @Override
    public void deleteInventory(Room room) {
        this.repository.deleteByRoomId(room);
    }

    @Override
    public Page<?> searchHotel(HotelSearchDto hotelSearchDto) {
        Pageable pageable = PageRequest.of(hotelSearchDto.getPageNumber(),hotelSearchDto.getPageSize());
        Long dayCount = ChronoUnit.DAYS.between(hotelSearchDto.getStartDate(),hotelSearchDto.getEndDate()) + 1;
        LocalDate today = LocalDate.now();
        LocalDate dayAfter60Days = today.plusDays(60);
        if(hotelSearchDto.getStartDate().isAfter(today)) {
            if (hotelSearchDto.getStartDate().isBefore(dayAfter60Days) &&
                    hotelSearchDto.getEndDate().isBefore(dayAfter60Days)) {
                log.info("Searching within next 2 months "+today);
                Page<HotelPriceDto> page = this.hotelMinPriceRepository.searchAvailableInventoriesBasedOnInput(pageable, hotelSearchDto.getCity(),
                        hotelSearchDto.getStartDate(),
                        hotelSearchDto.getEndDate());
                return page;
            } else {
                log.info("Searching outside next 2 months "+today);
                Page<Hotel> page = this.repository.searchAvailableInventoriesBasedOnInput
                        (pageable, hotelSearchDto.getCity(),
                                hotelSearchDto.getStartDate(),
                                hotelSearchDto.getEndDate(),
                                hotelSearchDto.getRoomCount(),
                                dayCount);
                return page.map(hotel -> this.modelMapper.map(hotel, HotelDto.class));
            }
        }
        else{
            throw new ResourceNotFoundException("Past dated search not allowed");
        }
    }
}
