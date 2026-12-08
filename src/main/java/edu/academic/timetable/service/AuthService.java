package edu.academic.timetable.service;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.JsonNode;

import edu.academic.timetable.dto.AuthResult;
import edu.academic.timetable.dto.LoginRequest;
import edu.academic.timetable.entity.UserAccount;
import edu.academic.timetable.repository.UserAccountRepository;

@Service
public class AuthService {
    private final Map<String, AuthResult> sessions = new ConcurrentHashMap<>();
    private final String clientId;
    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final boolean demoEnabled;

    public AuthService(UserAccountRepository users,
                       PasswordEncoder passwordEncoder,
                       @Value("${app.google.client-id:}") String clientId,
                       @Value("${app.auth.demo-enabled:true}") boolean demoEnabled) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.clientId = clientId;
        this.demoEnabled = demoEnabled;
    }

    public AuthResult demo(LoginRequest request) {
        if (!demoEnabled) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Demo login is disabled");
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        UserAccount account = users.findByEmailIgnoreCase(email).orElse(null);
        if (account == null || !passwordEncoder.matches(request.password(), account.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect");
        }
        return issue(account);
    }

    public AuthResult google(String credential) {
        if (clientId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Google sign-in is not configured. Set GOOGLE_CLIENT_ID.");
        }
        try {
            JsonNode claims = RestClient.create("https://oauth2.googleapis.com")
                    .get()
                    .uri(uri -> uri.path("/tokeninfo").queryParam("id_token", credential).build())
                    .retrieve().body(JsonNode.class);
            if (claims == null || !clientId.equals(claims.path("aud").asText())
                    || !"true".equals(claims.path("email_verified").asText())) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Google identity could not be verified");
            }
            String email = claims.path("email").asText().toLowerCase(Locale.ROOT);
            UserAccount account = users.findByEmailIgnoreCase(email).orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.FORBIDDEN, "This Google account is not registered for this application"));
            return issue(account);
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Google sign-in could not be verified");
        }
    }

    public AuthResult current(String authorizationHeader) { return requireUser(authorizationHeader); }

    public AuthResult requireUser(String authorizationHeader) {
        String token = authorizationHeader == null ? "" : authorizationHeader.replaceFirst("(?i)^Bearer\\s+", "").trim();
        AuthResult user = sessions.get(token);
        if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in to continue");
        return user;
    }

    public void requireAdmin(String authorizationHeader) {
        if (!"ADMIN".equals(requireUser(authorizationHeader).role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator access is required");
        }
    }

    private AuthResult issue(UserAccount account) {
        AuthResult user = new AuthResult(UUID.randomUUID().toString(), account.getName(), account.getEmail(), account.getRole().name());
        sessions.put(user.token(), user);
        return user;
    }
}
