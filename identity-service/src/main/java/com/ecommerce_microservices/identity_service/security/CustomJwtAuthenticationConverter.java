package com.ecommerce_microservices.identity_service.security;

import com.ecommerce_microservices.identity_service.enums.RoleType;
import com.ecommerce_microservices.identity_service.service.PermissionCacheService;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import java.util.Objects;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final PermissionCacheService permissionCacheService;
    private final JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter = createJwtGrantedAuthoritiesConverter();

    private static JwtGrantedAuthoritiesConverter createJwtGrantedAuthoritiesConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthoritiesClaimName("roles");
        grantedAuthoritiesConverter.setAuthorityPrefix("");
        return grantedAuthoritiesConverter;
    }

    @Override
    public AbstractAuthenticationToken convert(@NonNull Jwt jwt) {
        List<GrantedAuthority> authorities = new ArrayList<>(jwtGrantedAuthoritiesConverter.convert(jwt));

        UUID accountId = UUID.fromString(Objects.requireNonNull(jwt.getSubject()));
        boolean isAdmin = authorities.stream()
            .anyMatch(authority -> RoleType.ADMIN.name().equals(authority.getAuthority()));

        List<String> permissions = permissionCacheService.getPermissions(accountId, isAdmin);
        permissions.forEach(permission -> authorities.add(new SimpleGrantedAuthority(permission)));
        log.info("Loaded {} permissions for accountId: {}", permissions.size(), accountId);

        return new JwtAuthenticationToken(jwt, authorities);
    }

}
