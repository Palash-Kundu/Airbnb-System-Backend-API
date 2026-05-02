package com.ABL.AirBnb.DTO;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookingRequestDto {
    private Long hotelId;
    private Long roomId;
    private Integer roomCount;
    private LocalDate checkinDate;
    private LocalDate checkoutDate;

}
