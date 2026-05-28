package com.payment.service.provider;

import com.payment.model.Payment;

public interface PaymentProvider {
    
    /**
     * Process payment through the provider
     * @param payment Payment to process
     * @return Provider transaction ID
     */
    String processPayment(Payment payment);
    
    /**
     * Get provider name
     */
    String getProviderName();
}
