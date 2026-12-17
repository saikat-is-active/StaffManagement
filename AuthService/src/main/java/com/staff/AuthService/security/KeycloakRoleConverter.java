package com.staff.AuthService.security;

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

    private static final String CLIENT_ID =
            "auth-service-client";

    private final JwtGrantedAuthoritiesConverter scopeConverter =
            new JwtGrantedAuthoritiesConverter();

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {

        List<GrantedAuthority> authorities =
                new ArrayList<>();

        authorities.addAll(scopeConverter.convert(jwt));

        Map<String, Object> realmAccess =
                jwt.getClaimAsMap("realm_access");

        if (realmAccess != null) {

            Object roles = realmAccess.get("roles");

            if (roles instanceof Collection<?> roleList) {

                for (Object role : roleList) {

                    if (role instanceof String roleName) {

                        authorities.add(
                                new SimpleGrantedAuthority(
                                        "ROLE_" + roleName
                                )
                        );
                    }
                }
            }
        }

        Map<String, Object> resourceAccess =
                jwt.getClaimAsMap("resource_access");

        if (resourceAccess != null) {

            Object clientAccess =
                    resourceAccess.get(CLIENT_ID);

            if (clientAccess instanceof Map<?, ?> clientMap) {

                Object roles = clientMap.get("roles");

                if (roles instanceof Collection<?> roleList) {

                    for (Object role : roleList) {

                        if (role instanceof String roleName) {

                            authorities.add(
                                    new SimpleGrantedAuthority(
                                            "ROLE_" + roleName
                                    )
                            );
                        }
                    }
                }
            }
        }

        return authorities.stream()
                .distinct()
                .toList();
    }
}
