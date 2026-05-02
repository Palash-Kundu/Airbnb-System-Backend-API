package com.ABL.AirBnb.Repository;

import com.ABL.AirBnb.Entity.Hotel;
import com.ABL.AirBnb.Entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room,Long> {
    List<Room> findByTypeAndHotelId(String type, Hotel hotelId);
}
