package com.staff.UserService.security;

import com.staff.UserService.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

@Service("userAuthorizationService")
@RequiredArgsConstructor
public class UserAuthorizationService {

//    private final UserRepository userRepository;
//
//    public boolean canAccessUser(
//            Long userId,
//            Authentication authentication
//    ) {
//
//        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
//            return false;
//        }
//
//        boolean isAdmin = authentication.getAuthorities()
//                .stream()
//                .anyMatch(authority ->
//                        authority.getAuthority().equals("ROLE_ADMIN")
//                );
//
//        if (isAdmin) {
//            return true;
//        }
//
//        boolean isUser = authentication.getAuthorities()
//                .stream()
//                .anyMatch(authority ->
//                        authority.getAuthority().equals("ROLE_USER")
//                );
//
//        if (!isUser) {
//            return false;
//        }
//
//        String keycloakUserId =
//                jwtAuth.getToken().getSubject();
//
//        return userRepository.existsByIdAndKeycloakUserId(
//                userId,
//                keycloakUserId
//        );
//    }
//
//    public boolean isAdminService(Authentication authentication) {
//
//        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
//            return false;
//        }
//
//        String clientId =
//                jwtAuth.getToken().getClaimAsString("azp");
//
//        return "admin-service-client".equals(clientId);
//    }
//
//    public boolean isAuthService(Authentication authentication)
//    {
//        if(!(authentication instanceof JwtAuthenticationToken jwtAuth))
//        {
//            return false;
//        }
//        String clientId = jwtAuth.getToken().getClaimAsString("azp");
//        return "auth-service-client".equals(clientId);
//    }
}
