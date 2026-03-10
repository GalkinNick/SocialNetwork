package ru.skillbox.socialnetwork.dialog.client;


import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;


@Slf4j
@Component
@RequiredArgsConstructor
public class AuthClient {


    private final RestClient.Builder restClientBuilder;
    private RestClient restClient;
    @Value("${client.auth.url}")
    private String authUrl;

  /*  public AuthClient(
            @Value("${client.auth.url}") String authUrl,
            RestClient.Builder restClientBuilder
    ) {
        this.authUrl = authUrl;
        this.restClient = restClientBuilder
                .baseUrl(authUrl)
                .build();
    }*/

    @PostConstruct
    public void init() {
        this.restClient = restClientBuilder
                .baseUrl(authUrl)
                .build();
    }

    public boolean validateToken(String token) {
        try {
            log.debug("Validating token via mc-auth: {}", authUrl);

            Boolean isValid = restClient.get()
                    .uri("/api/v1/auth/validate?token=" + token)
                    .retrieve()
                    .body(Boolean.class);

            boolean result = Boolean.TRUE.equals(isValid);
            log.debug("Token validation result: {}", result);
            return result;

        } catch (RestClientException ex) {
            log.error("Error calling auth service: {}", ex.getMessage());
            return false;
        } catch (Exception ex) {
            log.warn("Token validation failed: {}", ex.getMessage());
            return false;
        }
    }


    /*@Value("${app.integration.auth-service-url}")
    private String authServiceUrl;

    private final RestTemplate restTemplate;

    public Boolean validate(String token) {

        HttpEntity<String> entity = new HttpEntity<>(token);

        ResponseEntity<Boolean> response = restTemplate.exchange(
                authServiceUrl, HttpMethod.GET, entity, Boolean.class);

        return response.getBody();

    }*/


    /*public UUID getUserFromToken(String tokenHeader) {

        if (tokenHeader == null || !tokenHeader.startsWith("Bearer ")) {
            throw new SecurityException("Access denied");
        }

        String token = tokenHeader.substring(7);

        if(!validate(token)) {
            throw new SecurityException("Access denied");
        }
        Claims claims = Jwts.parserBuilder()
                .build()
                .parseClaimsJws(token)
                .getBody();

        return UUID.fromString(claims.get("userId", String.class));
    }*/



}
