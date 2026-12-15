package com.ecommerce_microservices.user_service.service;

import com.ecommerce_microservices.user_service.dto.request.LoginRequest;
import com.ecommerce_microservices.user_service.dto.request.IntrospectRequest;
import com.ecommerce_microservices.user_service.dto.response.LoginResponse;
import com.ecommerce_microservices.user_service.dto.response.RefreshTokenResponse;
import com.ecommerce_microservices.user_service.dto.response.IntrospectResponse;
import com.nimbusds.jose.JOSEException;
import java.text.ParseException;

public interface AuthenticationService {

    LoginResponse login(LoginRequest request);

    void logout(String refreshToken) throws ParseException, JOSEException;

    RefreshTokenResponse refreshToken(String refreshToken);

    IntrospectResponse introspectToken(IntrospectRequest request);

}
