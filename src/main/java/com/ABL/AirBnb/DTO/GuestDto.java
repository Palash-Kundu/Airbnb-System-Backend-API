package com.ABL.AirBnb.DTO;

import com.ABL.AirBnb.Entity.Enums.Gender;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GuestDto {
    private Long guestId;
    private String name;
    private String email;
    private Gender gender;
    private Integer age;
}
