package com.ABL.AirBnb.Controller;

import com.ABL.AirBnb.Repository.BookingRepository;
import com.ABL.AirBnb.Service.BookingService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhook")
@RequiredArgsConstructor
public class WebhookController {
    @Value("${stripe_webhook_secret_key}")
    private String stripeSecretKey;
    private final BookingService bookingService;
    @PostMapping("/payment")
    public ResponseEntity<Void> capturePayments(@RequestBody String payload,
                                                @RequestHeader("Stripe-Signature") String stripeHeader){
        try{
            Event event = Webhook.constructEvent(payload, stripeHeader,stripeSecretKey);
            this.bookingService.capturePayment(event);
            return ResponseEntity.noContent().build();

        } catch (SignatureVerificationException e) {
            throw new RuntimeException(e);
        }

    }

}
