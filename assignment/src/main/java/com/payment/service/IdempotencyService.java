package com.payment.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class IdempotencyService {
    
    // In production, use Redis or a distributed cache
    private final Map<String, String> idempotencyStore = new ConcurrentHashMap<>();
    
    /**
     * Check if a request with this idempotency key has been processed
     * @param idempotencyKey Unique key for the request
     * @return Payment ID if exists, null otherwise
     */
    public String getPaymentId(String idempotencyKey) {
        return idempotencyStore.get(idempotencyKey);
    }
    
    /**
     * Store the idempotency key with payment ID
     * @param idempotencyKey Unique key for the request
     * @param paymentId Payment ID to store
     */
    public void storePaymentId(String idempotencyKey, String paymentId) {
        idempotencyStore.put(idempotencyKey, paymentId);
        log.info("Stored idempotency key: {} with payment ID: {}", idempotencyKey, paymentId);
    }
    
    /**
     * Generate idempotency key from request parameters
     */
    public String generateKey(String merchantId, String amount, String currency) {
        return String.format("%s:%s:%s", merchantId, amount, currency);
    }
}
