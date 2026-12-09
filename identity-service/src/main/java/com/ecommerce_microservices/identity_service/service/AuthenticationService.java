package com.ecommerce_microservices.identity_service.service;

import com.ecommerce_microservices.identity_service.dto.request.LoginRequest;
import com.ecommerce_microservices.identity_service.dto.request.RegisterRequest;
import com.ecommerce_microservices.identity_service.dto.request.IntrospectRequest;
import com.ecommerce_microservices.identity_service.dto.response.LoginResponse;
import com.ecommerce_microservices.identity_service.dto.response.RegisterResponse;
import com.ecommerce_microservices.identity_service.dto.response.RefreshTokenResponse;
import com.ecommerce_microservices.identity_service.dto.response.IntrospectResponse;
import com.nimbusds.jose.JOSEException;
import java.text.ParseException;

public interface AuthenticationService {

    LoginResponse login(LoginRequest request);

    RegisterResponse register(RegisterRequest request);

    void logout(String refreshToken) throws ParseException, JOSEException;

    RefreshTokenResponse refreshToken(String refreshToken);

    IntrospectResponse introspectToken(IntrospectRequest request);

}
