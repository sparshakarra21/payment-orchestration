package com.payment.service;

import com.payment.dto.CreatePaymentRequest;
import com.payment.dto.PaymentResponse;
import com.payment.model.Payment;
import com.payment.model.PaymentMethod;
import com.payment.model.PaymentStatus;
import com.payment.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {
    
    @Mock
    private PaymentRepository paymentRepository;
    
    @Mock
    private RoutingEngine routingEngine;
    
    @Mock
    private OrchestrationEngine orchestrationEngine;
    
    @Mock
    private IdempotencyService idempotencyService;
    
    @InjectMocks
    private PaymentService paymentService;
    
    private CreatePaymentRequest request;
    private Payment payment;
    
    @BeforeEach
    void setUp() {
        request = CreatePaymentRequest.builder()
                .merchantId("merchant123")
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .paymentMethod(PaymentMethod.CARD)
                .cardNumber("4111111111111111")
                .build();
        
        payment = Payment.builder()
                .id("payment123")
                .merchantId("merchant123")
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .status(PaymentStatus.SUCCESS)
                .paymentMethod(PaymentMethod.CARD)
                .provider("PROVIDER_A")
                .providerTransactionId("PA-12345")
                .retryCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
    
    @Test
    void testCreatePayment_Success() {
        // Arrange
        when(idempotencyService.generateKey(anyString(), anyString(), anyString()))
                .thenReturn("idempotency-key");
        when(idempotencyService.getPaymentId(anyString())).thenReturn(null);
        when(routingEngine.routePayment(any(), any())).thenReturn("PROVIDER_A");
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);
        when(orchestrationEngine.processPayment(any(Payment.class))).thenReturn(payment);
        
        // Act
        PaymentResponse response = paymentService.createPayment(request);
        
        // Assert
        assertNotNull(response);
        assertEquals("payment123", response.getId());
        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
        assertEquals("PROVIDER_A", response.getProvider());
        
        verify(paymentRepository, atLeastOnce()).save(any(Payment.class));
        verify(orchestrationEngine, times(1)).processPayment(any(Payment.class));
    }
    
    @Test
    void testCreatePayment_Idempotency() {
        // Arrange
        when(idempotencyService.generateKey(anyString(), anyString(), anyString()))
                .thenReturn("idempotency-key");
        when(idempotencyService.getPaymentId("idempotency-key")).thenReturn("payment123");
        when(paymentRepository.findById("payment123")).thenReturn(Optional.of(payment));
        
        // Act
        PaymentResponse response = paymentService.createPayment(request);
        
        // Assert
        assertNotNull(response);
        assertEquals("payment123", response.getId());
        
        verify(orchestrationEngine, never()).processPayment(any(Payment.class));
    }
    
    @Test
    void testGetPayment_Success() {
        // Arrange
        when(paymentRepository.findById("payment123")).thenReturn(Optional.of(payment));
        
        // Act
        PaymentResponse response = paymentService.getPayment("payment123");
        
        // Assert
        assertNotNull(response);
        assertEquals("payment123", response.getId());
        assertEquals(PaymentStatus.SUCCESS, response.getStatus());
    }
    
    @Test
    void testGetPayment_NotFound() {
        // Arrange
        when(paymentRepository.findById("invalid")).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(RuntimeException.class, () -> paymentService.getPayment("invalid"));
    }
    
    @Test
    void testGetPaymentStatus() {
        // Arrange
        when(paymentRepository.findById("payment123")).thenReturn(Optional.of(payment));
        
        // Act
        PaymentStatus status = paymentService.getPaymentStatus("payment123");
        
        // Assert
        assertEquals(PaymentStatus.SUCCESS, status);
    }
}
