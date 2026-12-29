package com.ecommerce_microservices.user_service.controller;

import com.ecommerce_microservices.user_service.dto.request.LoginRequest;
import com.ecommerce_microservices.user_service.dto.request.IntrospectRequest;
import com.ecommerce_microservices.user_service.dto.response.ApiResponse;
import com.ecommerce_microservices.user_service.dto.response.LoginResponse;
import com.ecommerce_microservices.user_service.dto.response.RefreshTokenResponse;
import com.ecommerce_microservices.user_service.dto.response.IntrospectResponse;
import com.ecommerce_microservices.user_service.service.AuthenticationService;
import com.ecommerce_microservices.user_service.util.CookieUtils;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.http.HttpStatus;
import com.nimbusds.jose.JOSEException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.text.ParseException;

@RestController
@RequestMapping("${api.prefix}/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    ApiResponse<LoginResponse> login(
        @Valid @RequestBody LoginRequest request,
        HttpServletResponse response
    ) {
        var data = authenticationService.login(request);
        CookieUtils.addRefreshToken(response, data.refreshToken());
        return ApiResponse.<LoginResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Login successful")
            .data(data)
            .build();
    }

    @PostMapping("/logout")
    ApiResponse<Void> logout(
        @CookieValue("refresh_token") String refreshToken,
        HttpServletResponse response
    ) throws ParseException, JOSEException {
        authenticationService.logout(refreshToken);
        CookieUtils.removeRefreshToken(response);
        return ApiResponse.<Void>builder()
            .code(HttpStatus.OK.value())
            .message("Logout successful")
            .build();
    }

    @PostMapping("/refresh-token")
    ApiResponse<RefreshTokenResponse> refreshToken(
        @CookieValue("refresh_token") String refreshToken,
        HttpServletResponse response
    ) {
        var data = authenticationService.refreshToken(refreshToken);
        CookieUtils.addRefreshToken(response, data.refreshToken());
        return ApiResponse.<RefreshTokenResponse>builder()
            .code(HttpStatus.OK.value())
            .message("Token refreshed successfully")
            .data(data)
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
