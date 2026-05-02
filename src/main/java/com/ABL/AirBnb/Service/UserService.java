package com.ABL.AirBnb.Service;

import com.ABL.AirBnb.Entity.Auth.User;
import com.ABL.AirBnb.Exceptions.ResourceNotFoundException;
import com.ABL.AirBnb.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService implements IUserService, UserDetailsService {
    private final UserRepository userRepository;
    @Override
    public User getUserById(Long userId) {
        return this.userRepository.findById(userId).orElseThrow(()->
                new ResourceNotFoundException("User is invalid"));
    }


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserDetails userDetails = this.userRepository.findByEmail(username).orElse(null);
        return userDetails;
    }

}
