package com.ABL.AirBnb.Controller;

import com.ABL.AirBnb.DTO.BookingDto;
import com.ABL.AirBnb.DTO.HotelBookingReportDto;
import com.ABL.AirBnb.DTO.HotelDto;
import com.ABL.AirBnb.Entity.Booking;
import com.ABL.AirBnb.Service.BookingService;
import com.ABL.AirBnb.Service.HotelService;
import com.ABL.AirBnb.Utility.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/hotelAdmin")
@RequiredArgsConstructor
public class HotelAdminController {
    private final ModelMapper modelMapper;
    private final BookingService bookingService;
    private final HotelService service;
    @GetMapping("/{hotelId}")
    public ResponseEntity<HotelDto> getHotelById(@PathVariable Long hotelId){
        HotelDto hotel = this.service.getHotelById(hotelId);
        return ResponseEntity.ok(hotel);
    }
    @PostMapping
    public ResponseEntity<HotelDto> createNewHotel(@RequestBody HotelDto newHotel){
        HotelDto hotelNewlyAdded = this.service.createNewHotel(newHotel);
        if(hotelNewlyAdded != null) return new ResponseEntity<>(hotelNewlyAdded, HttpStatus.CREATED);
        else return new ResponseEntity(HttpStatus.INTERNAL_SERVER_ERROR);
    }
    @PutMapping("/{hotelId}")
    public ResponseEntity<HotelDto> updateById(@PathVariable Long hotelId, @RequestBody HotelDto hotel){
        HotelDto updatedHotel = this.service.updateById(hotelId,hotel);
        return ResponseEntity.ok(updatedHotel);
    }
    @DeleteMapping("/{hotelId}")
    public ResponseEntity<ApiResponse<String>> deleteById(@PathVariable Long hotelId){
        String message = this.service.deleteById(hotelId) == true ? "Record deleted successfully with id : "+hotelId : "Error while deleting";
        return ResponseEntity.ok(new ApiResponse<>(message));
    }
    @PutMapping("/deleteHotelRecord/{hotelId}")
    public ResponseEntity<ApiResponse<Boolean>> deleteHotelRecord(@PathVariable Long hotelId){
        Boolean isDeleted = this.service.deleteRecordById(hotelId);
        return ResponseEntity.ok(new ApiResponse<>(isDeleted));
    }
    @PatchMapping("/activateHotel/{hotelId}")
    public ResponseEntity<HotelDto> activateHotel(@PathVariable Long hotelId){
        HotelDto activatedHotel = this.service.activeHotel(hotelId);
        return ResponseEntity.ok(activatedHotel);
    }
    @GetMapping("/getAllHotels")
    public ResponseEntity<List<HotelDto>> getAllHotels(){
        return ResponseEntity.ok(this.service.getAllHotels());
    }
    @GetMapping("/getBooking/hotel/{hotelId}")
    public ResponseEntity<List<BookingDto>> getAllBookings(@PathVariable Long hotelId){
        return ResponseEntity.ok(this.bookingService.getBookingsByHotel(hotelId));
    }
    @GetMapping("/getReport/{hotelId}")
    public ResponseEntity<HotelBookingReportDto> generateReport(@PathVariable Long hotelId,
                                                                @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy HH:mm") LocalDateTime startDate,
                                                                @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy HH:mm") LocalDateTime endDate){
        if(startDate == null) startDate = LocalDateTime.now().minusMonths(1);
        if(endDate == null) endDate = LocalDateTime.now();
        HotelBookingReportDto hotelBookingReportDto = this.bookingService.generateBookingReport(hotelId,startDate,endDate);
        return ResponseEntity.ok(hotelBookingReportDto);
    }






}
