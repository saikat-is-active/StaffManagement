package com.staff.AuthService.security;

import feign.RequestInterceptor;
import feign.RequestTemplate;

import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.authentication.AnonymousAuthenticationToken;

import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;

public class FeignTokenInterceptor
        implements RequestInterceptor {

    private final OAuth2AuthorizedClientManager clientManager;

    private static final String REGISTRATION_ID =
            "auth-service";

    public FeignTokenInterceptor(
            OAuth2AuthorizedClientManager clientManager
    ) {
        this.clientManager = clientManager;
    }

    @Override
    public void apply(RequestTemplate template) {

        AnonymousAuthenticationToken principal =
                new AnonymousAuthenticationToken(
                        "auth-service-key",
                        "auth-service-client",
                        AuthorityUtils.createAuthorityList(
                                "ROLE_SERVICE"
                        )
                );

        OAuth2AuthorizeRequest request =
                OAuth2AuthorizeRequest
                        .withClientRegistrationId(REGISTRATION_ID)
                        .principal(principal)
                        .build();

        OAuth2AuthorizedClient authorizedClient =
                clientManager.authorize(request);

        if (authorizedClient == null) {
            throw new IllegalStateException(
                    "Unable to obtain AuthService access token"
            );
        }

        String accessToken =
                authorizedClient.getAccessToken()
                        .getTokenValue();

        template.header(
                "Authorization",
                "Bearer " + accessToken
        );
    }
}

