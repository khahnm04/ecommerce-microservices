package com.ecommerce_microservices.user_service.service.impl;

import com.ecommerce_microservices.user_service.exception.ErrorCode;
import com.ecommerce_microservices.user_service.exception.UserServiceException;
import com.ecommerce_microservices.user_service.enums.TokenType;
import com.ecommerce_microservices.user_service.enums.PrincipalType;
import com.ecommerce_microservices.user_service.entity.RedisToken;
import com.ecommerce_microservices.user_service.entity.Account;
import com.ecommerce_microservices.user_service.dto.internal.TokenDetails;
import com.ecommerce_microservices.user_service.dto.request.LoginRequest;
import com.ecommerce_microservices.user_service.dto.request.IntrospectRequest;
import com.ecommerce_microservices.user_service.dto.response.LoginResponse;
import com.ecommerce_microservices.user_service.dto.response.RefreshTokenResponse;
import com.ecommerce_microservices.user_service.dto.response.IntrospectResponse;
import com.ecommerce_microservices.user_service.service.AuthenticationService;
import com.ecommerce_microservices.user_service.service.JwtService;
import com.ecommerce_microservices.user_service.service.RedisTokenService;
import com.ecommerce_microservices.user_service.repository.AccountRepository;
import com.ecommerce_microservices.user_service.repository.AdminRepository;
import com.ecommerce_microservices.user_service.repository.CustomerRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.text.ParseException;
import java.time.temporal.ChronoUnit;
import java.time.Instant;
import java.util.stream.Collectors;
import java.util.Collections;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "AUTHENTICATION-SERVICE")
public class AuthenticationServiceImpl implements AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RedisTokenService redisTokenService;
    private final AccountRepository accountRepository;
    private final AdminRepository adminRepository;
    private final CustomerRepository customerRepository;

    @Override
    public LoginResponse login(LoginRequest request) {
        String email = request.email();
        String password = request.password();

        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(email, password);
        Authentication authenticate = authenticationManager.authenticate(authenticationToken);

        Account account = (Account) authenticate.getPrincipal();
        if(account == null) {
            throw new UserServiceException(ErrorCode.ACCOUNT_NOT_FOUND);
        }

        if (request.principalType() == PrincipalType.ADMIN) {
            adminRepository.findByAccountIdAndDeletedAtIsNull(account.getId())
                .orElseThrow(() -> new UserServiceException(ErrorCode.ADMIN_NOT_FOUND));
        } else {
            customerRepository.findByAccountIdAndDeletedAtIsNull(account.getId())
                .orElseThrow(() -> new UserServiceException(ErrorCode.CUSTOMER_NOT_FOUND));
        }

        Set<String> roles = account.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toSet());

        String accessToken = jwtService.generateAccessToken(account.getId(), roles);
        TokenDetails refreshToken = jwtService.generateRefreshToken(account.getId());

        RedisToken redisToken = RedisToken.builder()
            .jwtId(refreshToken.jwtId())
            .accountId(account.getId())
            .expiration(refreshToken.ttlSeconds())
            .build();

        redisTokenService.saveToken(redisToken);

        account.setLastLoginAt(Instant.now());
        accountRepository.save(account);

        log.info("Account authenticated successfully, email: {}", account.getEmail());
        return LoginResponse.builder()
            .accountId(account.getId())
            .accessToken(accessToken)
            .refreshToken(refreshToken.value())
            .roles(roles)
            .build();
    }

    @Override
    public void logout(String refreshToken) throws ParseException, JOSEException {
        if (refreshToken == null) {
            throw new UserServiceException(ErrorCode.MISSING_LOGOUT_INFO);
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null) {
            throw new UserServiceException(ErrorCode.TOKEN_INVALID);
        }
        String accountId = authentication.getName();

        SignedJWT signedRefreshToken = jwtService.validateToken(refreshToken, TokenType.REFRESH_TOKEN);
        String refreshAccountId = signedRefreshToken.getJWTClaimsSet().getSubject();
        String refreshJwtId = signedRefreshToken.getJWTClaimsSet().getJWTID();

        if (!accountId.equals(refreshAccountId)) {
            throw new UserServiceException(ErrorCode.TOKEN_INVALID);
        }

        redisTokenService.deleteTokenByJwtId(refreshJwtId);

        Jwt jwt = (Jwt) authentication.getPrincipal();
        if(jwt == null) {
            throw new UserServiceException(ErrorCode.TOKEN_INVALID);
        }

        String accessJwtId = jwt.getId();
        Instant accessExpiration = jwt.getExpiresAt();
        long ttl = ChronoUnit.SECONDS.between(Instant.now(), accessExpiration);

        if (ttl > 0) {
            redisTokenService.saveToken(
                RedisToken.builder()
                    .jwtId(accessJwtId)
                    .accountId(UUID.fromString(accountId))
                    .expiration(ttl)
                    .build()
            );
        }
    }

    @Override
    public RefreshTokenResponse refreshToken(String refreshToken) {
        try {
            SignedJWT signedJWT = jwtService.validateToken(refreshToken, TokenType.REFRESH_TOKEN);

            String refreshTokenJwtId = signedJWT.getJWTClaimsSet().getJWTID();
            UUID accountId = UUID.fromString(signedJWT.getJWTClaimsSet().getSubject());

            // Gen new access token
            Account account = accountRepository.findByIdAndDeletedAtIsNull(accountId)
                .orElseThrow(() -> new UserServiceException(ErrorCode.ACCOUNT_NOT_FOUND));

            Set<String> roles = account.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

            String newAccessToken = jwtService.generateAccessToken(accountId, roles);

            // Gen new refresh token
            redisTokenService.deleteTokenByJwtId(refreshTokenJwtId);
            TokenDetails newRefreshToken = jwtService.generateRefreshToken(account.getId());

            RedisToken redisToken = RedisToken.builder()
                .jwtId(newRefreshToken.jwtId())
                .accountId(account.getId())
                .expiration(newRefreshToken.ttlSeconds())
                .build();

            redisTokenService.saveToken(redisToken);

            return RefreshTokenResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken.value())
                .build();

        } catch (ParseException | JOSEException e) {
            throw new UserServiceException(ErrorCode.TOKEN_INVALID);
        }
    }

    @Override
    public IntrospectResponse introspectToken(IntrospectRequest request) {
        try {
            SignedJWT signedJWT = jwtService.validateToken(request.token(), TokenType.ACCESS_TOKEN);

            String accountId = signedJWT.getJWTClaimsSet().getSubject();
            Set<String> roles = extractRoles(signedJWT.getJWTClaimsSet().getClaim("roles"));

            return IntrospectResponse.builder()
                .active(true)
                .accountId(accountId)
                .roles(roles)
                .build();

        } catch (ParseException | JOSEException e) {
            return IntrospectResponse.builder()
                .active(false)
                .build();
        }
    }

    private Set<String> extractRoles(Object rolesClaim) {
        if (rolesClaim == null) {
            return Collections.emptySet();
        }
        if (rolesClaim instanceof Collection<?> collection) {
            return collection.stream()
                .map(Object::toString)
                .collect(Collectors.toSet());
        }
        return Collections.emptySet();
    }

}
