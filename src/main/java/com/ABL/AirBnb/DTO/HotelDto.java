package com.ABL.AirBnb.DTO;

import com.ABL.AirBnb.Entity.HotelContactInfo;
import com.ABL.AirBnb.Entity.Room;
import jakarta.persistence.*;
import jakarta.validation.constraints.AssertFalse;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class HotelDto {
    private Long id;
    @Size(min = 5, max = 30)
    private String name;
    @Size(min = 5, max = 30)
    private String city;
    private String[] photos;
    private String[] amenities;
    @CreationTimestamp
    private LocalDateTime createdOn;
    @UpdateTimestamp
    private LocalDateTime updatedOn;
    private HotelContactInfo hotelContactInfo;

}
