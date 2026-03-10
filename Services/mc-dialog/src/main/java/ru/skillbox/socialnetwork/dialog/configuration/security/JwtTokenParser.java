package ru.skillbox.socialnetwork.dialog.configuration.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.skillbox.socialnetwork.dialog.dto.response.ValidationResponse;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Slf4j
@Component
public class JwtTokenParser {

    @Value("${jwt.secret}")
    private String jwtSecret;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public ValidationResponse parseToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String userIdStr = claims.getSubject();
            String email = claims.get("email", String.class);
            String firstName = claims.get("firstName", String.class);
            String lastName = claims.get("lastName", String.class);
            Boolean isBlocked = claims.get("isBlocked", Boolean.class);
            Boolean isDeleted = claims.get("isDeleted", Boolean.class);

            if (userIdStr == null) {
                log.error("JWT token doesn't contain subject (userId)");
                return null;
            }

            try {
                UUID userId = UUID.fromString(userIdStr);

                return ValidationResponse.builder()
                        .valid(true)
                        .userId(userId)
                        .email(email)
                        .build();

            } catch (IllegalArgumentException e) {
                log.error("Invalid UUID format in JWT subject: {}", userIdStr);
                return null;
            }

        } catch (Exception e) {
            log.error("Failed to parse JWT token: {}", e.getMessage());
            return null;
        }
    }

    public boolean isTokenExpired(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return claims.getExpiration().before(new java.util.Date());
        } catch (Exception e) {
            return true;
        }
    }
}
