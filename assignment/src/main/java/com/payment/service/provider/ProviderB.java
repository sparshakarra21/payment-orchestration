package com.payment.service.provider;

import com.payment.model.Payment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class ProviderB implements PaymentProvider {
    
    @Override
    public String processPayment(Payment payment) {
        log.info("Processing payment through Provider B - Payment ID: {}", payment.getId());
        
        // Simulate provider API call
        try {
            Thread.sleep(100); // Simulate network delay
            
            // Simulate 85% success rate
            if (Math.random() < 0.85) {
                String transactionId = "PB-" + UUID.randomUUID().toString();
                log.info("Provider B - Payment successful: {}", transactionId);
                return transactionId;
            } else {
                log.warn("Provider B - Payment failed");
                throw new RuntimeException("Provider B declined the payment");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Provider B processing interrupted", e);
        }
    }
    
    @Override
    public String getProviderName() {
        return "PROVIDER_B";
    }
}
