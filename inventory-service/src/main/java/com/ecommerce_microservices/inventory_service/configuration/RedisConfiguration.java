package com.ecommerce_microservices.inventory_service.configuration;

import com.ecommerce_microservices.inventory_service.configuration.properties.RedisProperties;
import com.ecommerce_microservices.inventory_service.dto.response.RolePermissionResponse;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Bean;
import tools.jackson.databind.json.JsonMapper;
import lombok.RequiredArgsConstructor;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

import static com.ecommerce_microservices.inventory_service.constant.CacheConstant.ROLE_PERMISSIONS_CACHE;

@Configuration
@Profile("!test")
@RequiredArgsConstructor
public class RedisConfiguration implements CachingConfigurer {

    private final RedisProperties redisProperties;
    private final JsonMapper jsonMapper;

    @Bean
    public LettuceConnectionFactory redisConnectionFactory() {
        RedisStandaloneConfiguration standaloneConfiguration = new RedisStandaloneConfiguration(
            redisProperties.getHost(), redisProperties.getPort()
        );
        String password = redisProperties.getPassword();
        if (password != null && !password.isBlank()) {
            standaloneConfiguration.setPassword(RedisPassword.of(password));
        }
        return new LettuceConnectionFactory(standaloneConfiguration);
    }

    @Bean
    public RedisCacheManager redisCacheManager(RedisConnectionFactory redisConnectionFactory) {
        GenericJacksonJsonRedisSerializer serializer = GenericJacksonJsonRedisSerializer.builder()
            .enableUnsafeDefaultTyping()
            .build();

        RedisCacheConfiguration initialCaches  = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofMinutes(10))
            .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer))
            .disableCachingNullValues();

        var rolePermissionsType = jsonMapper.getTypeFactory().constructCollectionType(List.class, RolePermissionResponse.class);
        var rolePermissionsCacheConfig = initialCaches
            .entryTtl(Duration.ofHours(1))
            .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(
                new JacksonJsonRedisSerializer<>(jsonMapper, rolePermissionsType)
            ));

        Map<String, RedisCacheConfiguration> cacheConfigs = new HashMap<>();
        cacheConfigs.put(ROLE_PERMISSIONS_CACHE, rolePermissionsCacheConfig);

        return RedisCacheManager.builder(redisConnectionFactory)
            .cacheDefaults(initialCaches)
            .withInitialCacheConfigurations(cacheConfigs)
            .transactionAware()
            .build();
    }

    @Override
    public CacheErrorHandler errorHandler() {
        return new LoggingCacheErrorHandler();
    }

}
