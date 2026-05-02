package com.ABL.AirBnb.Configurations;

import com.stripe.Stripe;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StripeConfig {
    public StripeConfig(@Value("${stripe_secret_key}") String apiKey){
        Stripe.apiKey = apiKey;
    }

}
