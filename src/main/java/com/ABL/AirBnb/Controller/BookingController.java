package com.ABL.AirBnb.Controller;

import com.ABL.AirBnb.DTO.BookingDto;
import com.ABL.AirBnb.DTO.BookingRequestDto;
import com.ABL.AirBnb.DTO.GuestDto;
import com.ABL.AirBnb.Entity.Booking;
import com.ABL.AirBnb.Service.BookingService;
import com.ABL.AirBnb.Utility.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/hotels/booking")
@Slf4j
public class BookingController {
    private final BookingService bookingService;
    @PostMapping("/initialise")
    public ResponseEntity<BookingDto> initiateBooking(@RequestBody BookingRequestDto bookingRequestDto){
        BookingDto booking = this.bookingService.initiateBooking(bookingRequestDto);
        return ResponseEntity.ok(booking);
    }
    @PostMapping("/addGuests/{bookingId}")
    public ResponseEntity<BookingDto> addGuestsToBooking(@PathVariable Long bookingId, @RequestBody List<GuestDto> guestList){
        log.info("Adding guests to the booking details with id : "+bookingId);
        BookingDto bookingDto = this.bookingService.addGuests(bookingId,guestList);
        return ResponseEntity.ok(bookingDto);
    }
    @GetMapping("/initiatePayment/{bookingId}")
    public ResponseEntity<ApiResponse<String>> initiatePaymentFlow(@PathVariable Long bookingId){
        String paymentRedirectUrl = this.bookingService.initiatePayment(bookingId);
        return ResponseEntity.ok(new ApiResponse<>(paymentRedirectUrl));
    }
    @GetMapping("/cancelBooking/{bookingId}")
    public ResponseEntity<Void> cancelBooking(@PathVariable Long bookingId){
        Boolean isDeleted = this.bookingService.cancelBooking(bookingId);
        if(isDeleted) return ResponseEntity.noContent().build();
        else return ResponseEntity.internalServerError().build();
    }

}
