package com.ecommerce_microservices.identity_service.controller;

import com.ecommerce_microservices.identity_service.dto.request.LoginRequest;
import com.ecommerce_microservices.identity_service.dto.request.IntrospectRequest;
import com.ecommerce_microservices.identity_service.dto.request.RegisterRequest;
import com.ecommerce_microservices.identity_service.dto.response.ApiResponse;
import com.ecommerce_microservices.identity_service.dto.response.LoginResponse;
import com.ecommerce_microservices.identity_service.dto.response.RegisterResponse;
import com.ecommerce_microservices.identity_service.dto.response.RefreshTokenResponse;
import com.ecommerce_microservices.identity_service.dto.response.IntrospectResponse;
import com.ecommerce_microservices.identity_service.service.AuthenticationService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.http.HttpStatus;
import com.nimbusds.jose.JOSEException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Cookie;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.text.ParseException;

@RestController
@RequiredArgsConstructor
@RequestMapping("${api.prefix}/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    ApiResponse<LoginResponse> login(
        @Valid @RequestBody LoginRequest request,
        HttpServletResponse response
    ) {
        var data = authenticationService.login(request);

        Cookie cookie = new Cookie("refresh_token", data.refreshToken());
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(14 * 24 * 60 * 60);
        response.addCookie(cookie);

        LoginResponse responseData = LoginResponse.builder()
            .accessToken(data.accessToken())
            .refreshToken(null)
            .roles(data.roles())
            .build();

        return ApiResponse.<LoginResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Login successful")
            .data(responseData)
            .build();
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<RegisterResponse> register(
        @Valid @RequestBody RegisterRequest request
    ) {
        var data = authenticationService.register(request);
        return ApiResponse.<RegisterResponse>builder()
            .code(HttpStatus.CREATED.value())
            .message("Account created successfully")
            .data(data)
            .build();
    }

    @PostMapping("/logout")
    ApiResponse<Void> logout(
        @CookieValue("refresh_token") String refreshToken,
        HttpServletResponse response
    ) throws ParseException, JOSEException {
        authenticationService.logout(refreshToken);

        Cookie cookie = new Cookie("refresh_token", "");
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Logout successful")
            .build();
    }

    @PostMapping("/refresh-token")
    ApiResponse<RefreshTokenResponse> refreshToken(
        @CookieValue("refresh_token") String refreshToken
    ) {
        var data = authenticationService.refreshToken(refreshToken);

        RefreshTokenResponse responseData = RefreshTokenResponse.builder()
            .accessToken(data.accessToken())
            .refreshToken(null)
            .build();

        return ApiResponse.<RefreshTokenResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Token refreshed successfully")
            .data(responseData)
            .build();
    }

    @PostMapping("/introspect")
    ApiResponse<IntrospectResponse> introspect(
        @Valid @RequestBody IntrospectRequest request
    ) {
        var data = authenticationService.introspectToken(request);
        return ApiResponse.<IntrospectResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Token introspected successfully")
            .data(data)
            .build();
    }

}
