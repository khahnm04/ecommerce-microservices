package com.ecommerce_microservices.payment_service.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import com.stripe.StripeClient;

@Configuration
public class StripeClientConfiguration {

    @Value("${stripe.api-key}")
    private String apiKey;

    @Bean
    StripeClient stripeClient() {
        return StripeClient.builder()
            .setApiKey(apiKey)
            .build();
    }

}
