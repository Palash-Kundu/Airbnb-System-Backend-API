package com.ABL.AirBnb.Service;

import com.ABL.AirBnb.Entity.Auth.User;
import org.springframework.stereotype.Repository;

public interface IUserService {
    User getUserById(Long userId);
}
