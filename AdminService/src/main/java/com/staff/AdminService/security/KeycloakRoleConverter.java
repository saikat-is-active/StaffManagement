package com.staff.AdminService.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import org.springframework.core.convert.converter.Converter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class KeycloakRoleConverter
        implements Converter<Jwt, Collection<GrantedAuthority>> {

    private static final String ADMIN_SERVICE_CLIENT =
            "admin-service-client";

    private final JwtGrantedAuthoritiesConverter scopeConverter =
            new JwtGrantedAuthoritiesConverter();

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {

        List<GrantedAuthority> authorities =
                new ArrayList<>();

        // Preserve OAuth2 scope authorities
        authorities.addAll(scopeConverter.convert(jwt));

        // Extract realm roles
        Map<String, Object> realmAccess =
                jwt.getClaimAsMap("realm_access");

        if (realmAccess != null) {

            Object roles = realmAccess.get("roles");

            if (roles instanceof Collection<?> roleList) {

                roleList.stream()
                        .filter(String.class::isInstance)
                        .map(String.class::cast)
                        .map(role ->
                                new SimpleGrantedAuthority(
                                        "ROLE_" + role
                                )
                        )
                        .forEach(authorities::add);
            }
        }

        // Extract AdminService client roles
        Map<String, Object> resourceAccess =
                jwt.getClaimAsMap("resource_access");

        if (resourceAccess != null) {

            Object clientAccess =
                    resourceAccess.get(ADMIN_SERVICE_CLIENT);

            if (clientAccess instanceof Map<?, ?> clientMap) {

                Object roles = clientMap.get("roles");

                if (roles instanceof Collection<?> roleList) {

                    roleList.stream()
                            .filter(String.class::isInstance)
                            .map(String.class::cast)
                            .map(role ->
                                    new SimpleGrantedAuthority(
                                            "ROLE_" + role
                                    )
                            )
                            .forEach(authorities::add);
                }
            }
        }

        return authorities.stream()
                .distinct()
                .toList();
    }
}