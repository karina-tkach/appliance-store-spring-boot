package com.appliances.stripe.service;

import com.appliances.stripe.dto.CheckoutRequest;
import com.appliances.stripe.dto.CheckoutResponse;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;


@Service
@Slf4j
public class StripeService {

    @Value("${stripe.api.secret-key}")
    private String stripeApiKey;

    public CheckoutResponse createCheckoutSession(String fullName, String email, Long userId, CheckoutRequest checkoutRequest) throws StripeException {
        log.info("Creating Stripe session");
        Stripe.apiKey = stripeApiKey;

        // Create Checkout Session parameters
        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(checkoutRequest.getSuccessUrl() + "?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(checkoutRequest.getCancelUrl())
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("uah")
                                                .setUnitAmount(checkoutRequest.getAmount()
                                                        .multiply(BigDecimal.valueOf(100))
                                                        .setScale(0, RoundingMode.HALF_UP)
                                                        .longValueExact())
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName("Appliance Shop Order")
                                                                .build())
                                                .build())
                                .build())
                .putMetadata("fullName", fullName)
                .putMetadata("email", email)
                .putMetadata("userId", String.valueOf(userId))
                .build();

        Session session = null;
        CheckoutResponse response = new CheckoutResponse();
        try {
            session = Session.create(params);
            response.setCheckoutId(session.getId());
            response.setStatus("SUCCESS");
            response.setCheckoutLink(session.getUrl());
            response.setMessage("Session created");

        } catch (StripeException e) {
            log.warn("Error creating Stripe session: {}", e.getMessage());

            CheckoutResponse errorResponse = new CheckoutResponse();
            errorResponse.setStatus("failure");
            errorResponse.setMessage("Failed to create Stripe session");
            return errorResponse;
        }

        log.info("Stripe session created: {}", session.getId());

        return response;
    }
    public Session getSessionDetails(String sessionId) throws StripeException {
        Stripe.apiKey = stripeApiKey;
        return Session.retrieve(sessionId);
    }
}
