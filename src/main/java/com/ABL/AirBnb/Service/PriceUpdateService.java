package com.ABL.AirBnb.Service;

import com.ABL.AirBnb.Entity.Hotel;
import com.ABL.AirBnb.Entity.HotelMinPrice;
import com.ABL.AirBnb.Entity.Inventory;
import com.ABL.AirBnb.Exceptions.ResourceNotFoundException;
import com.ABL.AirBnb.Repository.HotelMinPriceRepository;
import com.ABL.AirBnb.Repository.HotelRepository;
import com.ABL.AirBnb.Repository.InventoryRepository;
import com.ABL.AirBnb.Strategy.DynamicPricingCalculationService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PriceUpdateService implements IPriceUpdateService{
    private final InventoryRepository inventoryRepository;
    private final HotelRepository hotelRepository;
    private final DynamicPricingCalculationService dynamicPricingCalculationService;
    private final HotelMinPriceRepository hotelMinPriceRepository;
    @Override
    @Scheduled(cron = "0 */2 * * * *")
    public void updatedPrices() {
        //log.info("Getting all the hotels");
        int pageNo = 0;
        int PAGE_SIZE = 10;
        while(true){
            List<Hotel> hotels = this.hotelRepository.findAll(PageRequest.of(pageNo,PAGE_SIZE)).getContent();
            if(hotels.isEmpty()){
                break;
            }
            //log.info("Updating hotel with hotel list : "+hotels.size());
            for(Hotel hotel:hotels){
                this.updateHotelPrice(hotel);
            }
            pageNo++;
        }
    }


    public void updateHotelPrice(Hotel hotel){
        //log.info("Updating hotel with id : "+hotel.getId());
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusYears(1);
        //log.info("Hotel Id : "+hotel.getId() +"\n Start Date : "+startDate+"\n End Date : "+endDate);
        List<Inventory> inventoryList = this.inventoryRepository.findByHotelIdAndDateBetween(hotel,startDate,endDate);
        //log.info("Updating Inventory with inventory list : "+inventoryList.size());
        if(inventoryList.isEmpty()){
            return;
        }
        this.updateInventoryPrices(inventoryList);
        //log.info("Updating hotel min price");
        this.updateHotelMinPrice(hotel,inventoryList,startDate,endDate);
    }
    public void updateInventoryPrices(List<Inventory> inventoryList){
        for(Inventory inventory : inventoryList) {
            //log.info("Updating inventory with dynamic price  with id : "+inventory.getId());
            BigDecimal updatedPrice = this.dynamicPricingCalculationService.calculateDynamicPricing(inventory);
            //log.info("Updated price : "+updatedPrice);
            inventory.setPrice(updatedPrice);
            this.inventoryRepository.save(inventory);
        }
        return;
    }
    @Override
    public void updateHotelMinPrice(Hotel hotel, List<Inventory> inventoryList, LocalDate startDate, LocalDate endDate) {
        List<HotelMinPrice> listOfMinPrices = new ArrayList<>();
        for(LocalDate date = startDate ; date.isBefore(endDate) ; date=date.plusDays(1)){
            //log.info("\ndate : "+date);
            List<Inventory> listOnDay = new ArrayList<>();
            for(Inventory inventory : inventoryList){
                if(inventory.getDate().isEqual(date) && !inventory.getClosed()){
                    //log.info("Inventory added in list of min price");
                    listOnDay.add(inventory);
                }
            }
            if(!listOnDay.isEmpty()) {
                //log.info("Checking the least priced inventory");
                Collections.sort(listOnDay, Comparator.comparing(Inventory::getPrice));
                BigDecimal leastPriceOnDay = listOnDay.get(0).getPrice();
                Inventory inventoryWithLeastPrice = listOnDay.get(0);
                HotelMinPrice hotelMinPrice = HotelMinPrice.builder().id(null)
                                                            .price(leastPriceOnDay)
                                                            .date(date)
                                                            .hotelId(inventoryWithLeastPrice.getHotelId())
                                                            .closed(inventoryWithLeastPrice.getClosed())
                                                            .build();
                listOfMinPrices.add(hotelMinPrice);
            }
        }
        this.hotelMinPriceRepository.deleteAll();
        this.hotelMinPriceRepository.saveAll(listOfMinPrices);
    }

    @Override
    public BigDecimal calculateTotalPriceOfBooking(List<Inventory> inventoryList) {
        if(inventoryList.isEmpty()) throw new ResourceNotFoundException("No matching inventory found");
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (Inventory inventory1:inventoryList) {
            totalPrice = totalPrice.add(
                    BigDecimal.valueOf(
                            this.dynamicPricingCalculationService.calculateDynamicPricing(inventory1).doubleValue()));
        }
        return totalPrice;
    }


}
