package com.payment.service;

import com.payment.model.PaymentMethod;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
public class RoutingEngine {
    
    /**
     * Route payment to appropriate provider based on payment method and amount
     * Routing Logic:
     * - CARD payments -> Provider A
     * - UPI payments -> Provider B
     * - Fallback to Provider A if routing fails
     */
    public String routePayment(PaymentMethod paymentMethod, BigDecimal amount) {
        log.info("Routing payment - Method: {}, Amount: {}", paymentMethod, amount);
        
        String provider = switch (paymentMethod) {
            case CARD -> "PROVIDER_A";
            case UPI -> "PROVIDER_B";
        };
        
        log.info("Selected provider: {}", provider);
        return provider;
    }
    
    /**
     * Get fallback provider for retry scenarios
     */
    public String getFallbackProvider(String currentProvider) {
        return currentProvider.equals("PROVIDER_A") ? "PROVIDER_B" : "PROVIDER_A";
    }
}
