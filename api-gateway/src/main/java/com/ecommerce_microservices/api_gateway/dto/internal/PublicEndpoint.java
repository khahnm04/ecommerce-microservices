package com.ecommerce_microservices.api_gateway.dto.internal;

import org.springframework.http.HttpMethod;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PublicEndpoint {

    private String path;
    private HttpMethod method;

}
