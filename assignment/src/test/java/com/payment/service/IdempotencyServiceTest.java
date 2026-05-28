package com.payment.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IdempotencyServiceTest {
    
    private IdempotencyService idempotencyService;
    
    @BeforeEach
    void setUp() {
        idempotencyService = new IdempotencyService();
    }
    
    @Test
    void testGenerateKey() {
        // Act
        String key = idempotencyService.generateKey("merchant123", "100.00", "USD");
        
        // Assert
        assertEquals("merchant123:100.00:USD", key);
    }
    
    @Test
    void testStoreAndGetPaymentId() {
        // Arrange
        String key = "test-key";
        String paymentId = "payment123";
        
        // Act
        idempotencyService.storePaymentId(key, paymentId);
        String retrieved = idempotencyService.getPaymentId(key);
        
        // Assert
        assertEquals(paymentId, retrieved);
    }
    
    @Test
    void testGetPaymentId_NotFound() {
        // Act
        String retrieved = idempotencyService.getPaymentId("non-existent-key");
        
        // Assert
        assertNull(retrieved);
    }
}
