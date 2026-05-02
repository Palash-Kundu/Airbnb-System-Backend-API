package com.ABL.AirBnb.Entity;

import com.ABL.AirBnb.Entity.Auth.User;
import com.ABL.AirBnb.Entity.Enums.BookingStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "Booking")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hotel_id",nullable = false)
    private Hotel hotel;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "room_id",nullable = false)
    private Room room;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id",nullable = false)
    private User user;
    @Column(nullable = false)
    private Integer roomCount;
    @Column(nullable = false)
    private LocalDate checkinDate;
    @Column(nullable = false)
    private LocalDate checkoutDate;
    @Column(nullable = false,precision = 10,scale = 2)
    private BigDecimal amount;
    @CreationTimestamp
    private LocalDateTime createdOn;
    @UpdateTimestamp
    private LocalDateTime updatedOn;
    @Enumerated(value = EnumType.STRING)
    private BookingStatus status;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(joinColumns = @JoinColumn(name = "booking_id"),
                inverseJoinColumns = @JoinColumn(name = "guest_id"),
                name = "BookingGuest")
    private Set<Guest> guest;
    @Column(unique = true)
    private String paymentSessionId;


}
