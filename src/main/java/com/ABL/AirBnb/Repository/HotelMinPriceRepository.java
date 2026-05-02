package com.ABL.AirBnb.Repository;

import com.ABL.AirBnb.DTO.HotelPriceDto;
import com.ABL.AirBnb.Entity.Hotel;
import com.ABL.AirBnb.Entity.HotelMinPrice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface HotelMinPriceRepository extends JpaRepository<HotelMinPrice,Long> {
    @Query("""
            SELECT new com.ABL.AirBnb.DTO.HotelPriceDto(i.hotelId, 
            AVG(i.price))
            FROM HotelMinPrice i
            WHERE i.hotelId.city = :city
            AND  i.date BETWEEN :startDate AND :endDate
            AND i.closed = false
            GROUP BY i.hotelId
            """)
    Page<HotelPriceDto> searchAvailableInventoriesBasedOnInput
            (Pageable pageable,
             String city,
             LocalDate startDate,
             LocalDate endDate );
}
