package com.payment.service.provider;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProviderFactory {
    
    private final List<PaymentProvider> providers;
    
    /**
     * Get provider by name
     */
    public PaymentProvider getProvider(String providerName) {
        return providers.stream()
                .filter(p -> p.getProviderName().equals(providerName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Provider not found: " + providerName));
    }
}
