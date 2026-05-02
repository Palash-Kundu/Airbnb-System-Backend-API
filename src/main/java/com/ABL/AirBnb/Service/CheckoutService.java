package com.ABL.AirBnb.Service;

import com.ABL.AirBnb.Entity.Auth.User;
import com.ABL.AirBnb.Entity.Booking;
import com.ABL.AirBnb.Repository.BookingRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.checkout.Session;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class CheckoutService implements ICheckoutService{
    private final BookingRepository bookingRepository;
    @Override
    public String getCheckoutSession(Booking booking, String successUrl, String failureUrl) {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        try {
            log.info("Initiating payment with booking id : {}",booking.getBookingId());
            CustomerCreateParams customerParam = CustomerCreateParams.builder()
                    .setName(user.getUsername())
                    .setEmail(user.getEmail())
                    .build();
            Customer customer = Customer.create(customerParam);
            SessionCreateParams sessionParam = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setBillingAddressCollection(SessionCreateParams.BillingAddressCollection.REQUIRED)
                    .setCustomer(customer.getId())
                    .setSuccessUrl(successUrl)
                    .setCancelUrl(failureUrl)
                    .addLineItem(
                            SessionCreateParams.LineItem.builder()
                                    .setQuantity(booking.getRoomCount().longValue())
                                    .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                            .setCurrency("inr")
                                            .setUnitAmount(booking.getAmount().multiply(BigDecimal.valueOf(100L)).longValue())
                                            .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                    .setName(booking.getHotel().getName() + " : " + booking.getRoom().getType())
                                                    .setDescription(booking.getHotel().getId() + " : " + booking.getRoom().getId())
                                                    .setDescription("\nWe are almost confirming your booking.Just complete the payment\n")
                                                    .build()
                                            )
                                            .build())
                                    .build()
                    )
                    .build();
            Session session = Session.create(sessionParam);
            booking.setPaymentSessionId(session.getId());
            this.bookingRepository.save(booking);
            log.info("payment redirect URL passed : {}",session.getUrl());
            return session.getUrl();
        } catch (StripeException e) {
            throw new RuntimeException(e);
        }
    }
}
