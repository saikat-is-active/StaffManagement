package com.staff.AuthService.serviceImpl;

import com.staff.AuthService.client.AdminClient;
import com.staff.AuthService.client.UserClient;
import com.staff.AuthService.dto.AuthResponseDto;
import com.staff.AuthService.dto.KeycloakTokenResponse;
import com.staff.AuthService.dto.UserResponseDto;
import com.staff.AuthService.enums.AccountStatus;
import com.staff.AuthService.enums.Role;
import com.staff.AuthService.mapper.AuthMapper;
import com.staff.AuthService.model.Auth;
import com.staff.AuthService.repo.AuthRepo;
import com.staff.AuthService.service.AuthService;
import com.staff.AuthService.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthRepo authRepo;
    private final UserClient userClient;
    private final AdminClient adminClient;
    private final Keycloak keycloak;
    private final RestClient restClient;
    private final JwtUtil jwtUtil;

    @Value("${keycloak.realm}")
    private String realmName;
    @Value("${spring.security.oauth2.client.registration.auth-service.client-secret}")
    private String clientSecret;

    @Value("${spring.security.oauth2.client.provider.keycloak.token-uri}")
    private String token_uri;

    @Value("${spring.security.oauth2.client.registration.auth-service.client-id}")
    private String client_id;

    @Override
    public AuthResponseDto updatePassword(String email, String password) {
        System.out.println("Update Method Executed!");
        if(!checkAccountExists(email)){
            throw new RuntimeException("Account does not exist with this email : "+email);
        }

        Auth auth = authRepo.findByEmail(email);
        if (auth.getAccountStatus() != AccountStatus.PASSWORD_SET_UP_REQUIRED) {
            throw new RuntimeException("Password setup is not allowed for this account");
        }
        updatePasswordInKeycloak(password, auth.getKeycloakId());
        auth.setAccountStatus(AccountStatus.ACTIVE);

        adminClient.updateAccountOfUserInRequestEntry(auth.getUserId());
        userClient.updateAccountStatusByAuth(auth.getUserId());

        return AuthMapper.toDto(authRepo.save(auth),"");
    }

    @Override
    public AuthResponseDto Login(String email, String password, HttpServletResponse response) {
//        if(!checkAccountExists(email)){
//            throw new RuntimeException("Account does not exist with this email : "+email);
//        }
//        Auth auth = authRepo.findByEmail(email);
//        if(auth.getAccountStatus().equals(AccountStatus.INACTIVE)){
//            throw new RuntimeException("Account is no longer active");
//        }
        KeycloakTokenResponse tokenResponse = verifyViaKeycloak("login", "", email, password);
        if (tokenResponse == null) {
            throw new RuntimeException("Something Error Occured in Keycloak!");
        }
        Claims claims = jwtUtil.extractClaims(
                tokenResponse.getAccessToken());

        String keycloakUserId = claims.getSubject();
        Auth auth = authRepo.findByKeycloakId(keycloakUserId).orElseThrow();
        issueOrRemoveRefreshToken(response, tokenResponse.getRefreshToken(), 7 * 86400);

        return AuthMapper.toDto(auth, tokenResponse.getAccessToken());
    }

    @Override
    public AuthResponseDto diableAccount(Long userId, Long adminId) {

        UserResponseDto admin = userClient.getUserById(adminId);
        if(!admin.getRole().equals(Role.ADMIN)){
            throw new RuntimeException("User is not permitted to do the changes");
        }

        UserResponseDto user = userClient.getUserById(userId);
        if(!user.getRole().equals(Role.USER)){
            throw new RuntimeException("User is not valid");
        }

        Auth auth = authRepo.findByUserId(userId);
        System.out.println("Come to auth");
        if(auth == null) return null;

        auth.setAccountStatus(AccountStatus.INACTIVE);
        return AuthMapper.toDto(authRepo.save(auth),"");
    }

    @Override
    public AuthResponseDto createUserByAdmin(Long userId, Long adminId) {
        UserResponseDto response = userClient.getUserById(adminId);
        if(!response.getRole().equals(Role.ADMIN)){
            throw new RuntimeException("User is not permitted to do the changes");
        }
        UserResponseDto userDto = userClient.getUserById(userId);
        if(userDto == null || !userDto.getRole().equals(Role.USER)){
            throw new RuntimeException("User id is not valid");
        }
        if(checkAccountExists(userDto.getEmail()))
        {
            throw new RuntimeException("User Already Exist With this Email!");
        }
        try {
            var tokenResponse =
                    keycloak.tokenManager().getAccessToken();

            System.out.println(
                    "Keycloak Admin Client authenticated. Token type:"+
                    tokenResponse.getTokenType()
            );

        } catch (Exception e) {
            System.out.println("Keycloak Admin Client authentication failed"+ e);
            throw e;
        }
        String keycloakId = createUserInKeycloak(userDto);
        if(keycloakId.equals("")) {
            throw new RuntimeException("Something Error Occured!");
        }
        Auth auth = new Auth();
        auth.setUserId(userId);
        auth.setEmail(userDto.getEmail());
        auth.setRole(Role.USER);
        auth.setKeycloakId(keycloakId);
        auth.setAccountStatus(AccountStatus.PASSWORD_SET_UP_REQUIRED);
        return AuthMapper.toDto(authRepo.save(auth),"");
    }

    private boolean checkAccountExists(String email) {
        return authRepo.existsByEmail(email);
    }

    private String createUserInKeycloak(UserResponseDto userResponseDto) {
        UserRepresentation userRepresentation = new UserRepresentation();
        userRepresentation.setEnabled(true);
        userRepresentation.setEmail(userResponseDto.getEmail());
        userRepresentation.setUsername(userResponseDto.getEmail());
        userRepresentation.setEmailVerified(true);
        Response response = keycloak
                .realm(realmName)
                .users()
                .create(userRepresentation);
        System.out.println("Status:"+response.getStatus());
        if (response.getStatus() == 201) {
            String userId = CreatedResponseUtil.getCreatedId(response);
            RoleRepresentation roles = keycloak
                    .realm(realmName)
                    .roles()
                    .get(Role.USER.toString())
                    .toRepresentation();
            keycloak
                    .realm(realmName)
                    .users()
                    .get(userId)
                    .roles()
                    .realmLevel()
                    .add(List.of(roles));
            String location = response.getHeaderString("Location");
            String keycloakUserId = location.substring(
                    location.lastIndexOf("/") + 1);
            return keycloakUserId;

//        RealmResource realm =
//                keycloak.realm(realmName);
//
//        UserRepresentation user =
//                new UserRepresentation();
//
//        user.setUsername(userResponseDto.getEmail());
//        user.setEmail(userResponseDto.getEmail());
//        user.setEnabled(true);
//
//        String keycloakUserId;
//
//        try (Response response = realm.users().create(user)) {
//            System.out.println("Keycloak status:"+response.getStatus());
//            if (response.getStatus() != 201) {
//                throw new IllegalStateException(
//                        "Keycloak user creation failed: HTTP "
//                                + response.getStatus()
//                );
//            }
//
//            URI location = response.getLocation();
//
//            if (location == null) {
//                throw new IllegalStateException(
//                        "Keycloak did not return user location"
//                );
//            }
//
//            String path = location.getPath();
//
//            keycloakUserId =
//                    path.substring(path.lastIndexOf('/') + 1);
//        }
//
//        UserResource userResource =
//                realm.users().get(keycloakUserId);
//
//
//        RoleRepresentation roleRepresentation =
//                realm.roles()
//                        .get(String.valueOf(userResponseDto.getRole()))
//                        .toRepresentation();
//
//        userResource.roles()
//                .realmLevel()
//                .add(List.of(roleRepresentation));
        }
        throw new IllegalStateException(
                "Failed to provision user in Keycloak"
        );
    }

    private void issueOrRemoveRefreshToken(HttpServletResponse response, String refreshToken, long maxAgeSeconds) {
        ResponseCookie cookie = ResponseCookie
                .from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/api/v1/user")
                .maxAge(maxAgeSeconds)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    // Keycloak Verification
    private KeycloakTokenResponse verifyViaKeycloak(String purpose, String refreshToken,
                                                    String email, String password) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

        form.add("client_id", client_id);
        form.add("client_secret", clientSecret);
        if (purpose.equalsIgnoreCase("refresh")) {
            form.add("grant_type", "refresh_token");
            form.add("refresh_token", refreshToken);
        } else {
            form.add("grant_type", "password");
            form.add("username",
                    email);

            form.add("password",
                    password);
        }

        KeycloakTokenResponse tokenResponse = restClient.post()
                .uri(
                        token_uri)
                .contentType(
                        MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(
                        KeycloakTokenResponse.class);
        return tokenResponse;
    }

    private void updatePasswordInKeycloak(String password, String keycloakId)
    {
        RealmResource realm = keycloak.realm(realmName);

        UserResource userResource =
                realm.users().get(keycloakId);

        CredentialRepresentation credential =
                new CredentialRepresentation();

        credential.setType(
                CredentialRepresentation.PASSWORD
        );

        credential.setValue(password);
        credential.setTemporary(false);

        userResource.resetPassword(credential);
    }
}
