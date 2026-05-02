package com.ABL.AirBnb.Entity;

import com.ABL.AirBnb.Entity.Auth.User;
import com.ABL.AirBnb.Entity.Enums.Gender;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@Entity
public class Guest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long guestId;
    @Column(nullable = false)
    private String name;
    @Column(nullable = true,unique = true)
    private String email;
    @Column(nullable = false)
    @Enumerated(value = EnumType.STRING)
    private Gender gender;
    @Column(columnDefinition = "INTEGER DEFAULT 0")
    private Integer age;
    @ManyToOne
    @JoinColumn(name = "user_id",nullable = false)
    private User user;
    @ManyToMany(mappedBy = "guest")
    private Set<Booking> bookings;
}
