package com.ABL.AirBnb.Service;

import com.ABL.AirBnb.DTO.BookingDto;
import com.ABL.AirBnb.DTO.BookingRequestDto;
import com.ABL.AirBnb.DTO.GuestDto;
import com.ABL.AirBnb.DTO.HotelBookingReportDto;
import com.stripe.model.Event;

import java.time.LocalDateTime;
import java.util.List;

public interface IBookingService {
    BookingDto initiateBooking(BookingRequestDto bookingRequestDto);

    BookingDto addGuests(Long bookingId, List<GuestDto> guestList);

    String initiatePayment(Long bookingId);

    void capturePayment(Event event);

    List<BookingDto> getBookingsByHotel(Long hotelId);

    HotelBookingReportDto generateBookingReport(Long hotelId, LocalDateTime startDate, LocalDateTime endDate);
}
