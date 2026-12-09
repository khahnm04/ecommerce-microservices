package com.ecommerce_microservices.identity_service.service.impl;

import com.ecommerce_microservices.event.AccountCreatedEvent;
import com.ecommerce_microservices.identity_service.exception.ErrorCode;
import com.ecommerce_microservices.identity_service.exception.IdentityServiceException;
import com.ecommerce_microservices.identity_service.enums.RoleType;
import com.ecommerce_microservices.identity_service.entity.RedisToken;
import com.ecommerce_microservices.identity_service.entity.Account;
import com.ecommerce_microservices.identity_service.entity.Role;
import com.ecommerce_microservices.identity_service.dto.internal.TokenDetails;
import com.ecommerce_microservices.identity_service.dto.request.LoginRequest;
import com.ecommerce_microservices.identity_service.dto.request.RegisterRequest;
import com.ecommerce_microservices.identity_service.dto.request.IntrospectRequest;
import com.ecommerce_microservices.identity_service.dto.response.LoginResponse;
import com.ecommerce_microservices.identity_service.dto.response.RegisterResponse;
import com.ecommerce_microservices.identity_service.dto.response.RefreshTokenResponse;
import com.ecommerce_microservices.identity_service.dto.response.IntrospectResponse;
import com.ecommerce_microservices.identity_service.mapper.AccountMapper;
import com.ecommerce_microservices.identity_service.service.AuthenticationService;
import com.ecommerce_microservices.identity_service.service.JwtService;
import com.ecommerce_microservices.identity_service.service.RedisTokenService;
import com.ecommerce_microservices.identity_service.repository.AccountRepository;
import com.ecommerce_microservices.identity_service.repository.RoleRepository;
import com.ecommerce_microservices.identity_service.messaging.producer.AccountEventProducer;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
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
    private final PasswordEncoder passwordEncoder;
    private final AccountMapper accountMapper;
    private final JwtService jwtService;
    private final RedisTokenService redisTokenService;
    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final AccountEventProducer accountEventProducer;

    @Override
    public LoginResponse login(LoginRequest request) {
        String email = request.email();
        String password = request.password();

        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(email, password);
        Authentication authenticate = authenticationManager.authenticate(authenticationToken);

        Account account = (Account) authenticate.getPrincipal();
        if(account == null) {
            throw new IdentityServiceException(ErrorCode.ACCOUNT_NOT_FOUND);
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

        return LoginResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken.value())
            .roles(roles)
            .build();
    }

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        Account account = accountMapper.toAccount(request);
        account.setPassword(passwordEncoder.encode(request.password()));

        Role role = roleRepository.findByCodeAndDeletedAtIsNull(RoleType.CUSTOMER.name())
            .orElseThrow(() -> new IdentityServiceException(ErrorCode.ROLE_NOT_FOUND));
        account.addRole(role);

        try {
            accountRepository.save(account);
        } catch (DataIntegrityViolationException exception) {
            log.warn("Account registration failed, duplicate entry: email={}", account.getEmail());
            throw new IdentityServiceException(ErrorCode.ACCOUNT_ALREADY_EXISTS);
        }

        AccountCreatedEvent event = AccountCreatedEvent.builder()
            .accountId(account.getId())
            .email(account.getEmail())
            .build();

        accountEventProducer.send(event);
        return accountMapper.toRegisterResponse(account);
    }

    @Override
    public void logout(String refreshToken) throws ParseException, JOSEException {
        if (refreshToken == null) {
            throw new IdentityServiceException(ErrorCode.MISSING_LOGOUT_INFO);
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null) {
            throw new IdentityServiceException(ErrorCode.TOKEN_INVALID);
        }
        String accountId = authentication.getName();

        SignedJWT signedRefreshToken = jwtService.validateToken(refreshToken);
        String refreshAccountId = signedRefreshToken.getJWTClaimsSet().getSubject();
        String refreshJwtId = signedRefreshToken.getJWTClaimsSet().getJWTID();

        if (!accountId.equals(refreshAccountId)) {
            throw new IdentityServiceException(ErrorCode.TOKEN_INVALID);
        }

        redisTokenService.deleteTokenByJwtId(refreshJwtId);

        Jwt jwt = (Jwt) authentication.getPrincipal();
        if(jwt == null) {
            throw new IdentityServiceException(ErrorCode.TOKEN_INVALID);
        }

        String accessJwtId = jwt.getId();
        Instant accessExpiration = jwt.getExpiresAt();

        long ttl = ChronoUnit.SECONDS.between(
            Instant.now(),
            accessExpiration
        );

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
            SignedJWT signedJWT = jwtService.validateToken(refreshToken);
            UUID accountId = UUID.fromString(signedJWT.getJWTClaimsSet().getSubject());

            Account account = accountRepository.findByIdAndDeletedAtIsNull(accountId)
                .orElseThrow(() -> new IdentityServiceException(ErrorCode.ACCOUNT_NOT_FOUND));

            Set<String> roles = account.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

            String newAccessToken = jwtService.generateAccessToken(accountId, roles);

            return RefreshTokenResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .build();
        } catch (ParseException | JOSEException e) {
            throw new IdentityServiceException(ErrorCode.TOKEN_INVALID);
        }
    }

    @Override
    public IntrospectResponse introspectToken(IntrospectRequest request) {
        try {
            SignedJWT signedJWT = jwtService.validateToken(request.token());

            String userId = signedJWT.getJWTClaimsSet().getSubject();
            Set<String> roles = extractRoles(signedJWT.getJWTClaimsSet().getClaim("roles"));

            return IntrospectResponse.builder()
                .active(true)
                .userId(userId)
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
