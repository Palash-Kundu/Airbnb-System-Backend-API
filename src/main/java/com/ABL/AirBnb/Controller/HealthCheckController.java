package com.ABL.AirBnb.Controller;

import com.ABL.AirBnb.Utility.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class HealthCheckController {
    public ResponseEntity<ApiResponse<?>> checkHealth(){
        return ResponseEntity.ok(new ApiResponse<>("Ok"));
    }

}
