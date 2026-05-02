package com.ABL.AirBnb.Repository;

import com.ABL.AirBnb.Entity.Booking;
import com.ABL.AirBnb.Entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking,Long> {
    Optional<Booking> findByPaymentSessionId(String sessionId);

    Optional<List<Booking>> findByHotel(Hotel hotel);

    List<Booking> findByHotelAndCreatedOnBetween(Hotel hotel, LocalDateTime startDate, LocalDateTime endDate);
}
