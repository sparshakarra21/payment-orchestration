package com.payment.dto;

import com.payment.model.PaymentMethod;
import com.payment.model.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Payment response object containing payment details")
public class PaymentResponse {
    
    @Schema(description = "Unique payment identifier", example = "550e8400-e29b-41d4-a716-446655440000")
    private String id;
    
    @Schema(description = "Merchant identifier", example = "merchant123")
    private String merchantId;
    
    @Schema(description = "Payment amount", example = "100.00")
    private BigDecimal amount;
    
    @Schema(description = "Currency code", example = "USD")
    private String currency;
    
    @Schema(description = "Current payment status", example = "SUCCESS")
    private PaymentStatus status;
    
    @Schema(description = "Payment method used", example = "CARD")
    private PaymentMethod paymentMethod;
    
    @Schema(description = "Provider that processed the payment", example = "PROVIDER_A")
    private String provider;
    
    @Schema(description = "Transaction ID from the provider", example = "PA-12345-67890")
    private String providerTransactionId;
    
    @Schema(description = "Reason for failure (if applicable)", example = "Provider declined the payment")
    private String failureReason;
    
    @Schema(description = "Number of retry attempts", example = "0")
    private Integer retryCount;
    
    @Schema(description = "Payment creation timestamp", example = "2026-05-28T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Last update timestamp", example = "2026-05-28T10:30:01")
    private LocalDateTime updatedAt;
}
