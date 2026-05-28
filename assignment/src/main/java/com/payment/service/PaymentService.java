package com.payment.service;

import com.payment.dto.CreatePaymentRequest;
import com.payment.dto.PaymentResponse;
import com.payment.model.Payment;
import com.payment.model.PaymentStatus;
import com.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final RoutingEngine routingEngine;
    private final OrchestrationEngine orchestrationEngine;
    private final IdempotencyService idempotencyService;
    
    /**
     * Create and process a new payment
     */
    @Transactional
    public PaymentResponse createPayment(CreatePaymentRequest request) {
        log.info("Creating payment for merchant: {}", request.getMerchantId());
        
        // Check idempotency
        String idempotencyKey = idempotencyService.generateKey(
                request.getMerchantId(),
                request.getAmount().toString(),
                request.getCurrency()
        );
        
        String existingPaymentId = idempotencyService.getPaymentId(idempotencyKey);
        if (existingPaymentId != null) {
            log.info("Duplicate request detected, returning existing payment: {}", existingPaymentId);
            Payment existingPayment = paymentRepository.findById(existingPaymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));
            return mapToResponse(existingPayment);
        }
        
        // Route payment to provider
        String provider = routingEngine.routePayment(request.getPaymentMethod(), request.getAmount());
        
        // Create payment entity
        Payment payment = Payment.builder()
                .merchantId(request.getMerchantId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .status(PaymentStatus.PENDING)
                .paymentMethod(request.getPaymentMethod())
                .provider(provider)
                .cardNumber(request.getCardNumber())
                .upiId(request.getUpiId())
                .retryCount(0)
                .build();
        
        payment = paymentRepository.save(payment);
        
        // Store idempotency key
        idempotencyService.storePaymentId(idempotencyKey, payment.getId());
        
        // Process payment through orchestration engine
        payment = orchestrationEngine.processPayment(payment);
        
        return mapToResponse(payment);
    }
    
    /**
     * Fetch payment by ID
     */
    public PaymentResponse getPayment(String paymentId) {
        log.info("Fetching payment: {}", paymentId);
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentId));
        return mapToResponse(payment);
    }
    
    /**
     * Get all payments for a merchant
     */
    public List<PaymentResponse> getPaymentsByMerchant(String merchantId) {
        log.info("Fetching payments for merchant: {}", merchantId);
        return paymentRepository.findByMerchantId(merchantId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Get payment status
     */
    public PaymentStatus getPaymentStatus(String paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentId));
        return payment.getStatus();
    }
    
    private PaymentResponse mapToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .merchantId(payment.getMerchantId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .paymentMethod(payment.getPaymentMethod())
                .provider(payment.getProvider())
                .providerTransactionId(payment.getProviderTransactionId())
                .failureReason(payment.getFailureReason())
                .retryCount(payment.getRetryCount())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
