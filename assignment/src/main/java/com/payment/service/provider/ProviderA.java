package com.payment.service.provider;

import com.payment.model.Payment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class ProviderA implements PaymentProvider {
    
    @Override
    public String processPayment(Payment payment) {
        log.info("Processing payment through Provider A - Payment ID: {}", payment.getId());
        
        // Simulate provider API call
        try {
            Thread.sleep(100); // Simulate network delay
            
            // Simulate 80% success rate
            if (Math.random() < 0.8) {
                String transactionId = "PA-" + UUID.randomUUID().toString();
                log.info("Provider A - Payment successful: {}", transactionId);
                return transactionId;
            } else {
                log.warn("Provider A - Payment failed");
                throw new RuntimeException("Provider A declined the payment");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Provider A processing interrupted", e);
        }
    }
    
    @Override
    public String getProviderName() {
        return "PROVIDER_A";
    }
}
