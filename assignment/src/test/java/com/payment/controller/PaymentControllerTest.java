package com.payment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.dto.CreatePaymentRequest;
import com.payment.dto.PaymentResponse;
import com.payment.model.PaymentMethod;
import com.payment.model.PaymentStatus;
import com.payment.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private PaymentService paymentService;
    
    private CreatePaymentRequest request;
    private PaymentResponse response;
    
    @BeforeEach
    void setUp() {
        request = CreatePaymentRequest.builder()
                .merchantId("merchant123")
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .paymentMethod(PaymentMethod.CARD)
                .cardNumber("4111111111111111")
                .build();
        
        response = PaymentResponse.builder()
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
    void testCreatePayment_Success() throws Exception {
        // Arrange
        when(paymentService.createPayment(any(CreatePaymentRequest.class))).thenReturn(response);
        
        // Act & Assert
        mockMvc.perform(post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("payment123"))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.provider").value("PROVIDER_A"));
    }
    
    @Test
    void testCreatePayment_ValidationError() throws Exception {
        // Arrange - Invalid request (missing merchantId)
        CreatePaymentRequest invalidRequest = CreatePaymentRequest.builder()
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .paymentMethod(PaymentMethod.CARD)
                .build();
        
        // Act & Assert
        mockMvc.perform(post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testGetPayment_Success() throws Exception {
        // Arrange
        when(paymentService.getPayment(anyString())).thenReturn(response);
        
        // Act & Assert
        mockMvc.perform(get("/api/payments/payment123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("payment123"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }
    
    @Test
    void testGetPaymentStatus_Success() throws Exception {
        // Arrange
        when(paymentService.getPaymentStatus(anyString())).thenReturn(PaymentStatus.SUCCESS);
        
        // Act & Assert
        mockMvc.perform(get("/api/payments/payment123/status"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SUCCESS")));
    }
}
