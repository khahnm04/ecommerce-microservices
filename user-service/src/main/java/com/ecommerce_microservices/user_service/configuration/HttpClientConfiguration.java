package com.ecommerce_microservices.user_service.configuration;

import com.ecommerce_microservices.user_service.client.IdentityClient;
import com.ecommerce_microservices.user_service.interceptor.HttpClientInterceptor;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.client.RestClient;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Bean;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class HttpClientConfiguration {

    private final HttpClientInterceptor httpClientInterceptor;

    @Bean
    @Primary
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    @LoadBalanced
    public RestClient.Builder builder() {
        return RestClient.builder();
    }

    @Bean
    public IdentityClient userClient() {
        return createClient("http://IDENTITY-SERVICE", IdentityClient.class);
    }

    private <T> T createClient(String baseUrl, Class<T> clientType) {
        RestClient restClient = builder()
            .baseUrl(baseUrl)
            .requestInterceptor(httpClientInterceptor)
            .build();

        return HttpServiceProxyFactory
            .builderFor(RestClientAdapter.create(restClient))
            .build()
            .createClient(clientType);
    }

}
