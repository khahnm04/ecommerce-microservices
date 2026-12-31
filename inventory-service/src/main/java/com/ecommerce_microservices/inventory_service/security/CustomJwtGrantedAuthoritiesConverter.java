package com.ecommerce_microservices.inventory_service.security;

import com.ecommerce_microservices.inventory_service.dto.response.RolePermissionResponse;
import com.ecommerce_microservices.inventory_service.service.RolePermissionService;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.core.convert.converter.Converter;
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
        var authorization = OAuth2AccessToken.TokenType.BEARER.getValue() + " " + source.getTokenValue();

        List<RolePermissionResponse> rolePermissions = rolePermissionService.getRolePermissionsByRoleCodes(authorization, roles);
        List<GrantedAuthority> grantedAuthorities = new ArrayList<>();

        rolePermissions.forEach(rolePermission -> {
            grantedAuthorities.add(new SimpleGrantedAuthority("ROLE_" + rolePermission.roleCode()));
            if (rolePermission.permissionCodes() != null && !rolePermission.permissionCodes().isEmpty()) {
                rolePermission.permissionCodes().forEach(permissionCode ->
                    grantedAuthorities.add(new SimpleGrantedAuthority(permissionCode))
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
