package com.ABL.AirBnb.Controller;

import com.ABL.AirBnb.DTO.LoginDto;
import com.ABL.AirBnb.DTO.LoginResponse;
import com.ABL.AirBnb.DTO.SignUpDto;
import com.ABL.AirBnb.DTO.UserDto;
import com.ABL.AirBnb.Security.AuthService;
import com.ABL.AirBnb.Utility.ApiResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.weaver.SignatureUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    private final AuthService authService;
    @PostMapping("/signUp")
    public ResponseEntity<UserDto> signUp(@RequestBody SignUpDto signUpDto){
        return new ResponseEntity<>(this.authService.signUp(signUpDto), HttpStatus.CREATED);
    }
    @GetMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginDto loginDto, HttpServletResponse httpServletResponse){
        List<String> tokens = this.authService.login(loginDto);
        log.info("tokens : "+tokens);
        Cookie cookie = new Cookie("refreshToken",tokens.get(1));
        cookie.setHttpOnly(true);
        httpServletResponse.addCookie(cookie);
        LoginResponse loginResponse = LoginResponse.builder()
                                                    .email(loginDto.getEmail())
                                                    .accessToken(tokens.get(0))
                                                    .build();
        return ResponseEntity.ok(new ApiResponse<>(loginResponse));


    }
    @GetMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(HttpServletRequest request){
        LoginResponse loginResponse = this.authService.refresh(request);
        return ResponseEntity.ok(new ApiResponse<>(loginResponse));
    }
}
