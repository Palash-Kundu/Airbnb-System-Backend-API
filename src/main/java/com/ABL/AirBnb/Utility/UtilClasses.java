package com.ABL.AirBnb.Utility;

import com.ABL.AirBnb.Entity.Auth.User;
import org.springframework.security.core.context.SecurityContextHolder;

public class UtilClasses {
    public static String DELETED_FLAG_N = "N";
    public static String DELETED_FLAG_Y = "Y";
    public static User getCurrentUser(){
        return (User)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

}
