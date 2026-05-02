package com.ABL.AirBnb.Entity;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable // can be embedded or integrated into other object without creating separate table
public class HotelContactInfo {
    @Size(min = 10, max = 80)
    private String completeAddress;
    @Size(min = 5, max = 30)
    private String landmark;
    @Email
    private String email;
    private String phoneNo;
    private String website;
}
