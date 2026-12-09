package com.ecommerce_microservices.identity_service.entity;

import org.springframework.data.redis.core.index.Indexed;
import org.springframework.data.redis.core.TimeToLive;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.annotation.Id;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.util.concurrent.TimeUnit;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@RedisHash("redis_token")
public class RedisToken {

    @Id
    private String jwtId;

    @Indexed
    private UUID accountId;

    @TimeToLive(unit = TimeUnit.SECONDS)
    private Long expiration;

}
