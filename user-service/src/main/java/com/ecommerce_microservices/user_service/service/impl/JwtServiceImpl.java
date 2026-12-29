package com.ecommerce_microservices.user_service.service.impl;

import com.ecommerce_microservices.user_service.configuration.properties.JwtProperties;
import com.ecommerce_microservices.user_service.exception.ErrorCode;
import com.ecommerce_microservices.user_service.exception.UserServiceException;
import com.ecommerce_microservices.user_service.enums.TokenType;
import com.ecommerce_microservices.user_service.dto.internal.TokenDetails;
import com.ecommerce_microservices.user_service.service.JwtService;
import com.ecommerce_microservices.user_service.service.RedisTokenService;
import org.springframework.stereotype.Service;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import java.text.ParseException;
import java.time.temporal.ChronoUnit;
import java.time.Instant;
import java.util.Date;
import java.util.Set;
import java.util.UUID;

import static com.ecommerce_microservices.user_service.constant.JwtConstant.JWT_ISSUER;
import static com.ecommerce_microservices.user_service.constant.JwtConstant.ROLES;
import static com.ecommerce_microservices.user_service.constant.JwtConstant.TOKEN_TYPE;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {

    private final JwtProperties jwtProperties;
    private final RedisTokenService redisTokenService;

    @Override
    public String generateAccessToken(UUID accountId, Set<String> roles) {
        // Header
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        Date issueTime = new Date();
        Date expiredTime = new Date(Instant.now()
            .plus(jwtProperties.getAccessTokenExpiration(), ChronoUnit.SECONDS)
            .toEpochMilli());
        String jwtId = UUID.randomUUID().toString();

        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
            .subject(String.valueOf(accountId))
            .issuer(JWT_ISSUER)
            .claim(ROLES, roles)
            .issueTime(issueTime)
            .expirationTime(expiredTime)
            .jwtID(jwtId)
            .claim(TOKEN_TYPE, TokenType.ACCESS_TOKEN)
            .build();

        // Payload
        Payload payload = new Payload(claimsSet.toJSONObject());

        // Signature
        JWSObject jwsObject = new JWSObject(header, payload);
        try {
            jwsObject.sign(new MACSigner(jwtProperties.getSecretKey()));
        } catch (JOSEException _) {
            throw new UserServiceException(ErrorCode.TOKEN_GENERATION_FAILED);
        }
        return jwsObject.serialize();
    }

    @Override
    public TokenDetails generateRefreshToken(UUID accountId) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        Date issueTime = new Date();
        Date expiredTime = new Date(Instant.now()
            .plus(jwtProperties.getRefreshTokenExpiration(), ChronoUnit.SECONDS)
            .toEpochMilli());
        long ttlSeconds = ChronoUnit.SECONDS.between(Instant.now(), expiredTime.toInstant());
        String jwtId = UUID.randomUUID().toString();

        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
            .subject(String.valueOf(accountId))
            .issuer(JWT_ISSUER)
            .issueTime(issueTime)
            .expirationTime(expiredTime)
            .claim(TOKEN_TYPE, TokenType.REFRESH_TOKEN)
            .jwtID(jwtId)
            .build();

        // Payload
        Payload payload = new Payload(claimsSet.toJSONObject());

        // Signature
        JWSObject jwsObject = new JWSObject(header, payload);
        try {
            jwsObject.sign(new MACSigner(jwtProperties.getSecretKey()));
        } catch (JOSEException _) {
            throw new UserServiceException(ErrorCode.TOKEN_GENERATION_FAILED);
        }
        String token = jwsObject.serialize();
        return TokenDetails.builder()
            .value(token)
            .jwtId(jwtId)
            .ttlSeconds(ttlSeconds)
            .build();
    }

    @Override
    public SignedJWT validateToken(String token, TokenType expectedType) throws ParseException, JOSEException {
        SignedJWT signedJWT = SignedJWT.parse(token);
        JWTClaimsSet claims = signedJWT.getJWTClaimsSet();

        if (!signedJWT.verify(new MACVerifier(jwtProperties.getSecretKey()))) {
            throw new UserServiceException(ErrorCode.TOKEN_INVALID);
        }

        if (claims.getExpirationTime().before(new Date())) {
            throw new UserServiceException(ErrorCode.TOKEN_EXPIRED);
        }

        String type = (String) claims.getClaim(TOKEN_TYPE);
        if (!expectedType.name().equals(type)) {
            throw new UserServiceException(ErrorCode.TOKEN_INVALID);
        }

        boolean inRedis = redisTokenService.existsByJwtId(claims.getJWTID());
        if (expectedType == TokenType.REFRESH_TOKEN) {
            if (!inRedis) throw new UserServiceException(ErrorCode.TOKEN_INVALID);
        } else {
            if (inRedis) throw new UserServiceException(ErrorCode.TOKEN_INVALID);
        }
        return signedJWT;
    }

}
