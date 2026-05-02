package com.ABL.AirBnb.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(uniqueConstraints = @UniqueConstraint
        (name = "hotel-room-date",
         columnNames = {"hotel_id","room_id","date"}))
public class Inventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(nullable = false,name = "hotel_id")
    private Hotel hotelId;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(nullable = false,name = "room_id")
    private Room roomId;
    @Column(nullable = false)
    private LocalDate date;
    @Column(nullable = false,columnDefinition = "INTEGER DEFAULT 0")
    private int reservedCount;
    @Column(nullable = false,columnDefinition = "INTEGER DEFAULT 0")
    private int bookedCount;
    @Column(nullable = false,columnDefinition = "INTEGER DEFAULT 0")
    private int totalCount;
    @Column(nullable = false,precision = 3,scale = 2)
    private BigDecimal surgeFactor;
    @Column(nullable = false,precision = 10,scale = 2)
    private BigDecimal price;
    @Column(nullable = false)
    private String city;
    @Column(nullable = false)
    private Boolean closed;
    @CreationTimestamp
    private LocalDateTime createdOn;
    @UpdateTimestamp
    private LocalDateTime updatedOn;

}
