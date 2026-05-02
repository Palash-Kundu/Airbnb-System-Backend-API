package com.ABL.AirBnb.DTO;

import com.ABL.AirBnb.Entity.Enums.BookingStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookingDto {
    private Long bookingId;
    private Integer roomCount;
    private LocalDate checkinDate;
    private LocalDate checkoutDate;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    private BookingStatus status;
    private Set<GuestDto> guest;
    @JsonProperty("totalAmount")
    private BigDecimal amount;
}
