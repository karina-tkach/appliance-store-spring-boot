package com.appliances.stripe.controller;

import com.appliances.order.model.PaymentMethod;
import com.appliances.order.service.OrderService;
import com.appliances.stripe.service.StripeService;
import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

//stripe listen --forward-to localhost:8080/api/stripe/webhook
@RestController
@RequestMapping("/api/stripe")
@RequiredArgsConstructor
public class StripeController {
    private final OrderService orderService;
    private final StripeService stripeService;

    @Value("${stripe.secret-webhook-key}")
    private String stripeWebHookKey;

    @PostMapping("/webhook")
    public ResponseEntity<?> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader
    ) throws MessagingException, UnsupportedEncodingException, EventDataObjectDeserializationException {
        String endpointSecret = stripeWebHookKey;
        Event event;

        try {
            event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
        } catch (SignatureVerificationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid signature"));
        }

        if ("checkout.session.completed".equals(event.getType())) {
            Session session = (Session) event.getDataObjectDeserializer().deserializeUnsafe();
            if (session != null) {
                Long userId = Long.valueOf(session.getMetadata().get("userId"));
                orderService.createOrder(userId, PaymentMethod.ONLINE);
            }
        }

        return ResponseEntity.ok("Webhook processed");
    }

    @GetMapping("/get-session")
    public ResponseEntity<?> getSessionDetails(
            @RequestParam("session_id") String sessionId
    ) {
        try {
            // Retrieve session details from Stripe
            Session session = stripeService.getSessionDetails(sessionId);

            // Create a map/Dto with the required fields
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("amount_total", session.getAmountTotal());
            responseData.put("metadata", session.getMetadata());
            responseData.put("payment_status", session.getPaymentStatus());
            responseData.put("status", session.getStatus());

            return ResponseEntity.ok(responseData);
        } catch (StripeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Failed to retrieve session details"));
        }
    }
}
