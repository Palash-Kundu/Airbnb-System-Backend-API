package com.ABL.AirBnb.Security;

import com.ABL.AirBnb.DTO.LoginDto;
import com.ABL.AirBnb.DTO.LoginResponse;
import com.ABL.AirBnb.DTO.SignUpDto;
import com.ABL.AirBnb.DTO.UserDto;
import com.ABL.AirBnb.Entity.Auth.User;
import com.ABL.AirBnb.Entity.Enums.Role;
import com.ABL.AirBnb.Exceptions.ResourceNotFoundException;
import com.ABL.AirBnb.Exceptions.StateMismatchException;
import com.ABL.AirBnb.Exceptions.UnauthorizedDeniedAccessException;
import com.ABL.AirBnb.Repository.UserRepository;
import com.ABL.AirBnb.Service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService implements IAuthService{
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDto signUp(SignUpDto signUpDto) {
        User user = this.userRepository.findByEmail(signUpDto.getEmail()).orElse(null);
        if(user == null){
            User newUser = User.builder()
                                .email(signUpDto.getEmail())
                                .id(null)
                                .password(this.passwordEncoder.encode(signUpDto.getPassword()))
                                .roleSet(Set.of(Role.GUEST))
                                .build();
            newUser = this.userRepository.save(newUser);
            return this.modelMapper.map(newUser,UserDto.class);
        }
        else{
            throw new StateMismatchException("User with  email "+signUpDto.getEmail()+" already exits");
        }
    }

    @Override
    public List<String> login(LoginDto loginDto) {
        log.info("Login Service : "+loginDto.getEmail()+" : "+loginDto.getPassword());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getEmail(),
                                                        loginDto.getPassword())
                );
        log.info("Authenticated? : "+authentication.isAuthenticated());
        User user = (User)authentication.getPrincipal();
        List<String> tokens = new ArrayList<>();
        String accessToken = this.jwtService.generateAccessToke(user);
        String refreshToken = this.jwtService.generateRefreshToken(user);
        tokens.add(accessToken);
        tokens.add(refreshToken);
        log.info(accessToken+" : "+refreshToken);
        return tokens;
    }

    @Override
    public LoginResponse refresh(HttpServletRequest request) {
        if(request == null){
            throw new BadCredentialsException("URL Request Invalid");
        }
        else{
            Cookie[] cookies = request.getCookies();
            String[] refreshTokenArray = new String[100];
            String refreshToken = "";
            int index = 0;
            for(Cookie cookie:cookies){
                if(cookie.getName().equalsIgnoreCase("refreshToken")){
                    refreshTokenArray[index++] = cookie.getValue();
                }
            }
            if(refreshTokenArray.length >= 1){
                refreshToken = refreshTokenArray[0];
            }
            Long userId = this.jwtService.getUserIdFromJwtToke(refreshToken);
            if(userId == null) throw new UnauthorizedDeniedAccessException("Please login again");
            User user = this.userRepository.findById(userId).orElseThrow(()->new ResourceNotFoundException("No user found with id : "+userId));
            String accessToken = this.jwtService.generateAccessToke(user);
            return new LoginResponse(user.getEmail(),accessToken);
        }
    }

    @Override
    public Boolean logout() {
        return null;
    }

}
