package com.payment.service;

import com.payment.model.Payment;
import com.payment.model.PaymentStatus;
import com.payment.repository.PaymentRepository;
import com.payment.service.provider.PaymentProvider;
import com.payment.service.provider.ProviderFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrchestrationEngine {
    
    private final ProviderFactory providerFactory;
    private final RoutingEngine routingEngine;
    private final PaymentRepository paymentRepository;
    
    @Value("${payment.retry.max-attempts:3}")
    private int maxRetryAttempts;
    
    @Value("${payment.retry.backoff-delay:1000}")
    private long backoffDelay;
    
    /**
     * Orchestrate payment processing with retry and failover logic
     */
    public Payment processPayment(Payment payment) {
        log.info("Starting payment orchestration for payment ID: {}", payment.getId());
        
        payment.setStatus(PaymentStatus.PROCESSING);
        payment = paymentRepository.save(payment);
        
        // Attempt payment with retry logic
        for (int attempt = 0; attempt < maxRetryAttempts; attempt++) {
            try {
                log.info("Payment attempt {} of {}", attempt + 1, maxRetryAttempts);
                
                // Get provider
                PaymentProvider provider = providerFactory.getProvider(payment.getProvider());
                
                // Process payment
                String transactionId = provider.processPayment(payment);
                
                // Update payment as successful
                payment.setProviderTransactionId(transactionId);
                payment.setStatus(PaymentStatus.SUCCESS);
                payment.setRetryCount(attempt);
                payment = paymentRepository.save(payment);
                
                log.info("Payment successful - ID: {}, Transaction ID: {}", 
                        payment.getId(), transactionId);
                return payment;
                
            } catch (Exception e) {
                log.error("Payment attempt {} failed: {}", attempt + 1, e.getMessage());
                
                payment.setRetryCount(attempt + 1);
                payment.setFailureReason(e.getMessage());
                
                // If not last attempt, try failover
                if (attempt < maxRetryAttempts - 1) {
                    // Switch to fallback provider
                    String fallbackProvider = routingEngine.getFallbackProvider(payment.getProvider());
                    log.info("Switching to fallback provider: {}", fallbackProvider);
                    payment.setProvider(fallbackProvider);
                    
                    // Exponential backoff
                    try {
                        Thread.sleep(backoffDelay * (attempt + 1));
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                } else {
                    // Final failure
                    payment.setStatus(PaymentStatus.FAILED);
                    payment = paymentRepository.save(payment);
                    log.error("Payment failed after {} attempts - ID: {}", maxRetryAttempts, payment.getId());
                }
            }
        }
        
        return payment;
    }
}
