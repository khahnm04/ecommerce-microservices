package com.ecommerce_microservices.product_service.security;

import com.ecommerce_microservices.product_service.dto.request.RolePermissionRequest;
import com.ecommerce_microservices.product_service.dto.response.RolePermissionResponse;
import com.ecommerce_microservices.product_service.service.RolePermissionService;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.jspecify.annotations.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomJwtGrantedAuthoritiesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private final RolePermissionService rolePermissionService;

    @Override
    public Collection<GrantedAuthority> convert(@NonNull Jwt source) {
        String accountId = source.getSubject();
        List<String> roles = extractRoles(source.getClaim("roles"));
        var authorization = "Bearer " + source.getTokenValue();

        var rolePermission = rolePermissionService.getPermissionByRoleCodes(authorization, roles);
        List<GrantedAuthority> grantedAuthorities = new ArrayList<>();

        rolePermission.forEach(role -> {
            grantedAuthorities.add(new SimpleGrantedAuthority("ROLE_" + role.code()));
            if (role.permissions() != null && !role.permissions().isEmpty()) {
                role.permissions().forEach(permission -> grantedAuthorities
                    .add(new SimpleGrantedAuthority(permission))
                );
            }
        });

        List<String> authorities = grantedAuthorities.stream().map(GrantedAuthority::getAuthority).toList();
        log.info("Resolved authorities for accountId={}, roles={}, authorities={}", accountId, roles, authorities);

        return grantedAuthorities;
    }

    private List<String> extractRoles(Object rolesClaim) {
        if (rolesClaim instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        return List.of();
    }

}
