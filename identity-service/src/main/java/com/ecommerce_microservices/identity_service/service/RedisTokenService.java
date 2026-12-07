package com.ecommerce_microservices.identity_service.service;

import com.ecommerce_microservices.identity_service.entity.RedisToken;

public interface RedisTokenService {

    void saveToken(RedisToken token);

    void deleteTokenByJwtId(String jwtId);

    boolean existsByJwtId(String jwtId);

}
