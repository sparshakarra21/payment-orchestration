package com.payment.controller;

import com.payment.dto.CreatePaymentRequest;
import com.payment.dto.PaymentResponse;
import com.payment.model.PaymentStatus;
import com.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Payment Management", description = "APIs for managing payment transactions")
public class PaymentController {
    
    private final PaymentService paymentService;
    
    @Operation(
        summary = "Create a new payment",
        description = "Creates and processes a new payment transaction. Supports CARD and UPI payment methods with automatic routing, retry, and failover."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Payment created successfully",
            content = @Content(schema = @Schema(implementation = PaymentResponse.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request - validation error"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Internal server error"
        )
    })
    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Payment request details",
                required = true,
                content = @Content(schema = @Schema(implementation = CreatePaymentRequest.class))
            )
            @Valid @RequestBody CreatePaymentRequest request) {
        log.info("Received create payment request for merchant: {}", request.getMerchantId());
        PaymentResponse response = paymentService.createPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @Operation(
        summary = "Get payment by ID",
        description = "Retrieves payment details by payment ID"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Payment found",
            content = @Content(schema = @Schema(implementation = PaymentResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Payment not found"
        )
    })
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPayment(
            @Parameter(description = "Payment ID", required = true)
            @PathVariable String paymentId) {
        log.info("Received get payment request for ID: {}", paymentId);
        PaymentResponse response = paymentService.getPayment(paymentId);
        return ResponseEntity.ok(response);
    }
    
    @Operation(
        summary = "Get payments by merchant",
        description = "Retrieves all payments for a specific merchant"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Payments retrieved successfully",
            content = @Content(schema = @Schema(implementation = PaymentResponse.class))
        )
    })
    @GetMapping("/merchant/{merchantId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByMerchant(
            @Parameter(description = "Merchant ID", required = true)
            @PathVariable String merchantId) {
        log.info("Received get payments request for merchant: {}", merchantId);
        List<PaymentResponse> responses = paymentService.getPaymentsByMerchant(merchantId);
        return ResponseEntity.ok(responses);
    }
    
    @Operation(
        summary = "Get payment status",
        description = "Retrieves the current status of a payment"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Status retrieved successfully"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Payment not found"
        )
    })
    @GetMapping("/{paymentId}/status")
    public ResponseEntity<PaymentStatus> getPaymentStatus(
            @Parameter(description = "Payment ID", required = true)
            @PathVariable String paymentId) {
        log.info("Received get payment status request for ID: {}", paymentId);
        PaymentStatus status = paymentService.getPaymentStatus(paymentId);
        return ResponseEntity.ok(status);
    }
}
