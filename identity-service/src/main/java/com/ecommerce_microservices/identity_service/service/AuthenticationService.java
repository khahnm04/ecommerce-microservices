package com.ecommerce_microservices.identity_service.service;

import com.ecommerce_microservices.identity_service.dto.request.LoginRequest;
import com.ecommerce_microservices.identity_service.dto.request.IntrospectRequest;
import com.ecommerce_microservices.identity_service.dto.response.LoginResponse;
import com.ecommerce_microservices.identity_service.dto.response.IntrospectResponse;
import com.nimbusds.jose.JOSEException;
import java.text.ParseException;

public interface AuthenticationService {

    LoginResponse login(LoginRequest request);

    LoginResponse refreshToken(String refreshToken);

    void logout(String refreshToken) throws ParseException, JOSEException;

    IntrospectResponse introspectToken(IntrospectRequest request);

}
