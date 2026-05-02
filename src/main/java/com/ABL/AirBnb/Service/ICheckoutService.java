package com.ABL.AirBnb.Service;

import com.ABL.AirBnb.Entity.Booking;

public interface ICheckoutService {
    String getCheckoutSession(Booking booking, String successUrl, String failureUrl);
}
