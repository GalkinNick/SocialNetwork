package ru.skillbox.socialnetwork.dialog.configuration.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.skillbox.socialnetwork.dialog.client.AuthClient;
import ru.skillbox.socialnetwork.dialog.dto.response.ValidationResponse;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenValidator {

    private final AuthClient authClient;
    private final JwtTokenParser jwtTokenParser;


    public ValidationResponse validateAndParse(String token) {

        if (!authClient.validateToken(token)) {
            log.warn("Token rejected by auth service");
            return null;
        }

        if (jwtTokenParser.isTokenExpired(token)) {
            log.warn("Token is expired");
            return null;
        }

        ValidationResponse response = jwtTokenParser.parseToken(token);

        if (response == null) {
            log.warn("Failed to parse token");
            return null;
        }

        if (!response.isValid()) {
            log.warn("User {} is blocked", response.getUserId());
            response.setValid(false);
            return response;
        }


        log.debug("Token validated successfully for user: {}", response.getUserId());
        return response;
    }

    public boolean validate(String token) {
        try {
            if (!authClient.validateToken(token)) {
                log.debug("Token validation failed by auth service");
                return false;
            }

            if (jwtTokenParser.isTokenExpired(token)) {
                log.debug("Token is expired");
                return false;
            }

            ValidationResponse response = jwtTokenParser.parseToken(token);
            return response != null && response.isValid();

        } catch (Exception e) {
            log.error("Error validating token in WebSocket interceptor", e);
            return false;
        }
    }

    public UUID validateAndGetUserId(String token) {
        try {
            ValidationResponse response = validateAndParse(token);
            return response != null && response.isValid() ? response.getUserId() : null;
        } catch (Exception e) {
            log.error("Error getting userId from token", e);
            return null;
        }
    }
}
