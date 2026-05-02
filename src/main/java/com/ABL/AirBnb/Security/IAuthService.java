package com.ABL.AirBnb.Security;

import com.ABL.AirBnb.DTO.LoginDto;
import com.ABL.AirBnb.DTO.LoginResponse;
import com.ABL.AirBnb.DTO.SignUpDto;
import com.ABL.AirBnb.DTO.UserDto;
import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.List;

public interface IAuthService {
    UserDto signUp(SignUpDto signUpDto);
    List<String> login(LoginDto loginDto);
    LoginResponse refresh(HttpServletRequest request);
    Boolean logout();
}
