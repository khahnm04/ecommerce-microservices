package com.ecommerce_microservices.user_service.client;

import com.ecommerce_microservices.user_service.dto.response.ApiResponse;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import java.util.UUID;

@HttpExchange()
public interface IdentityClient {

    @PostExchange("/internal/api/v1/permissions/codes")
    ApiResponse<List<String>> getPermissionCodes(
        @RequestParam UUID accountId,
        @RequestParam boolean isAdmin
    );

}
