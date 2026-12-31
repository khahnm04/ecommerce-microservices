package com.ecommerce_microservices.payment_service.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import com.paypal.sdk.authentication.ClientCredentialsAuthModel;
import com.paypal.sdk.PaypalServerSdkClient;
import com.paypal.sdk.Environment;
import org.slf4j.event.Level;

@Configuration
public class PaypalClientConfiguration {

    @Value("${paypal.client-id}")
    private String clientId;

    @Value("${paypal.client-secret}")
    private String clientSecret;

    @Bean
    PaypalServerSdkClient paypalServerSdkClient() {
        return new PaypalServerSdkClient.Builder()
            .loggingConfig(builder -> builder
                .level(Level.INFO)
                .requestConfig(logConfigBuilder -> logConfigBuilder.body(true))
                .responseConfig(logConfigBuilder -> logConfigBuilder.body(true)))
            .httpClientConfig(configBuilder -> configBuilder.timeout(30))
            .clientCredentialsAuth(new ClientCredentialsAuthModel.Builder(
                clientId,
                clientSecret
            ).build())
            .environment(Environment.SANDBOX)
            .build();
    }

}
