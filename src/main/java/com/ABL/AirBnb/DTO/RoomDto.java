package com.ABL.AirBnb.DTO;

import com.ABL.AirBnb.Entity.Hotel;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RoomDto {
    private Long id;
    //private HotelDto hotelId;
    private String type;
    private BigDecimal basePrice;
    private int capacity;
    private int totalCount;
    private String[] photos;
    private String[] amenities;
    @CreationTimestamp
    private LocalDateTime createdOn;
    @UpdateTimestamp
    private LocalDateTime updatedOn;
}
