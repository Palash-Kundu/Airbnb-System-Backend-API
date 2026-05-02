package com.ABL.AirBnb.Entity;

import com.ABL.AirBnb.Entity.Auth.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Hotels")
@ToString
public class Hotel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    private String city;
    @Column(columnDefinition = "TEXT[]")
    private String[] photos;
    @Column(columnDefinition = "TEXT[]")
    private String[] amenities;
    @CreationTimestamp
    private LocalDateTime createdOn;
    @UpdateTimestamp
    private LocalDateTime updatedOn;
    @Embedded
    private HotelContactInfo hotelContactInfo;
    @Column(columnDefinition = " BOOL DEFAULT 'FALSE'")
    private Boolean isActive;
    @Column(nullable = false)
    @OneToMany(mappedBy = "hotelId", fetch = FetchType.LAZY)// Connected to Room table with hotelId column because each Room object has M:1 mapping with Hotel
    @JsonIgnore
    private List<Room> roomList;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User owner;
    @Column(nullable = true,columnDefinition = "VARCHAR DEFAULT 'N'")
    private String deletedFlag;
}
