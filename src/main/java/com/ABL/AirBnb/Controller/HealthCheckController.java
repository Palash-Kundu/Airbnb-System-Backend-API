package com.ABL.AirBnb.Controller;

import com.ABL.AirBnb.Utility.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/applicationHealth")
public class HealthCheckController {
    @GetMapping
    public ResponseEntity<ApiResponse<?>> checkHealth(){
        return ResponseEntity.ok(new ApiResponse<>("Unlock seamless stays with the Airbnb Backend API — where smart bookings meet secure connections!"));
    }

}
