package com.ecommerce_microservices.product_service.service;

import com.ecommerce_microservices.product_service.client.UserClient;
import com.ecommerce_microservices.product_service.exception.ErrorCode;
import com.ecommerce_microservices.product_service.exception.ProductServiceException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "PERMISSION-CACHE-SERVICE")
public class PermissionCacheService {

    private final UserClient userClient;

    @Cacheable(cacheNames = "admin_perms", key = "#accountId")
    public List<String> getPermissions(UUID accountId, boolean isAdmin) {
        var permissionCodes = userClient.getPermissionCodes(accountId, isAdmin);
        if(permissionCodes == null || permissionCodes.code() != 200 || permissionCodes.data() == null) {
            throw new ProductServiceException(ErrorCode.EXTERNAL_SERVICE_ERROR);
        }
        return permissionCodes.data();
    }

    @CacheEvict(cacheNames = "admin_perms", key = "#accountId")
    public void evictByAccountId(UUID accountId) {
        log.info("Permission cache evicted for accountId: {}", accountId);
    }

    @CacheEvict(cacheNames = "admin_perms", allEntries = true)
    public void evictAll() {
        log.info("All permission caches evicted");
    }

}
