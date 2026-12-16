package com.staff.AdminService.config;

import com.staff.AdminService.security.FeignTokenInterceptor;

import feign.RequestInterceptor;

import org.springframework.context.annotation.Bean;

import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;

public class FeignConfig {

    @Bean
    public RequestInterceptor requestInterceptor(
            OAuth2AuthorizedClientManager clientManager
    ) {

        return new FeignTokenInterceptor(clientManager);
    }
}
