package com.payment.dto;

import com.payment.model.PaymentMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request object for creating a new payment")
public class CreatePaymentRequest {
    
    @Schema(description = "Unique identifier for the merchant", example = "merchant123", required = true)
    @NotBlank(message = "Merchant ID is required")
    private String merchantId;
    
    @Schema(description = "Payment amount", example = "100.00", required = true)
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;
    
    @Schema(description = "Currency code (ISO 4217)", example = "USD", required = true)
    @NotBlank(message = "Currency is required")
    private String currency;
    
    @Schema(description = "Payment method type", example = "CARD", required = true, allowableValues = {"CARD", "UPI"})
    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;
    
    @Schema(description = "Card number (required for CARD payments)", example = "4111111111111111")
    private String cardNumber;
    
    @Schema(description = "UPI ID (required for UPI payments)", example = "user@upi")
    private String upiId;
}
