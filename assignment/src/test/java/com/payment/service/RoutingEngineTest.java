package com.payment.service;

import com.payment.model.PaymentMethod;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoutingEngineTest {
    
    private RoutingEngine routingEngine;
    
    @BeforeEach
    void setUp() {
        routingEngine = new RoutingEngine();
    }
    
    @Test
    void testRoutePayment_Card_ReturnsProviderA() {
        // Act
        String provider = routingEngine.routePayment(PaymentMethod.CARD, new BigDecimal("100.00"));
        
        // Assert
        assertEquals("PROVIDER_A", provider);
    }
    
    @Test
    void testRoutePayment_UPI_ReturnsProviderB() {
        // Act
        String provider = routingEngine.routePayment(PaymentMethod.UPI, new BigDecimal("50.00"));
        
        // Assert
        assertEquals("PROVIDER_B", provider);
    }
    
    @Test
    void testGetFallbackProvider_FromA_ReturnsB() {
        // Act
        String fallback = routingEngine.getFallbackProvider("PROVIDER_A");
        
        // Assert
        assertEquals("PROVIDER_B", fallback);
    }
    
    @Test
    void testGetFallbackProvider_FromB_ReturnsA() {
        // Act
        String fallback = routingEngine.getFallbackProvider("PROVIDER_B");
        
        // Assert
        assertEquals("PROVIDER_A", fallback);
    }
}
