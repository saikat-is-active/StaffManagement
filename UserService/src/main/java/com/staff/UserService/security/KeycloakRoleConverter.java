package com.staff.UserService.security;

import org.springframework.core.convert.converter.Converter;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class KeycloakRoleConverter
        implements Converter<Jwt, Collection<GrantedAuthority>> {

    private static final String USER_SERVICE_CLIENT =
            "user-service-client";

    private final JwtGrantedAuthoritiesConverter scopeConverter =
            new JwtGrantedAuthoritiesConverter();

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {

        List<GrantedAuthority> authorities =
                new ArrayList<>();

        // Preserve OAuth2 scopes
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

        // Extract UserService client roles
        Map<String, Object> resourceAccess =
                jwt.getClaimAsMap("resource_access");

        if (resourceAccess != null) {

            Object clientAccess =
                    resourceAccess.get(USER_SERVICE_CLIENT);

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
