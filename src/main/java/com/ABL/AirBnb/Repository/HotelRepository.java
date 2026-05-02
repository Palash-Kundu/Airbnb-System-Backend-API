package com.ABL.AirBnb.Repository;

import com.ABL.AirBnb.Entity.Auth.User;
import com.ABL.AirBnb.Entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HotelRepository extends JpaRepository<Hotel,Long> {
    boolean existsByName(String name);

    boolean existsByHotelContactInfoEmail(String email);

    List<Hotel> findByOwner(User user);
}
