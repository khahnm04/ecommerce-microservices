package com.ecommerce_microservices.notification_service.security;

import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.jspecify.annotations.NonNull;
import com.nimbusds.jwt.SignedJWT;
import java.text.ParseException;

@Component
public class CustomJwtDecoder implements JwtDecoder {

    @NonNull
    @Override
    public Jwt decode(@NonNull String token) throws JwtException {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            return new Jwt(
                token,
                signedJWT.getJWTClaimsSet().getIssueTime().toInstant(),
                signedJWT.getJWTClaimsSet().getExpirationTime().toInstant(),
                signedJWT.getHeader().toJSONObject(),
                signedJWT.getJWTClaimsSet().toJSONObject()
            );
        } catch (ParseException exception) {
            throw new RuntimeException(exception);
        }
    }

}
