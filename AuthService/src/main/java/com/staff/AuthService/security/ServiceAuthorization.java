package com.staff.AuthService.security;

import org.springframework.security.core.Authentication;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.stereotype.Component;

@Component("serviceAuthorization")
public class ServiceAuthorization {

    public boolean isAdminService(Authentication authentication) {

        System.out.println("Authorities: "
                + authentication.getAuthorities());

        System.out.println("Authentication type: "
                + authentication.getClass().getName());

        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            return false;
        }

        String clientId =
                jwtAuth.getToken().getClaimAsString("azp");

        return "admin-service-client".equals(clientId);
    }
}
