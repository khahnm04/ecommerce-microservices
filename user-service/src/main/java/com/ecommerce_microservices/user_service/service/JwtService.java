package com.ecommerce_microservices.user_service.service;

import com.ecommerce_microservices.user_service.enums.TokenType;
import com.ecommerce_microservices.user_service.dto.internal.TokenDetails;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.SignedJWT;
import java.text.ParseException;
import java.util.Set;
import java.util.UUID;

public interface JwtService {

    String generateAccessToken(UUID accountId, Set<String> roles);

    TokenDetails generateRefreshToken(UUID accountId);

    SignedJWT validateToken(String token, TokenType expectedType) throws ParseException, JOSEException;

}
