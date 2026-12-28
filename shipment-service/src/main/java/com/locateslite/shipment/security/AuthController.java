package com.locateslite.shipment.security;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();
    private final String adminHash;
    private final String viewerHash;
    private final JwtEncoder encoder;

    public AuthController(SecretKey key,
            @Value("${app.security.admin-password}") String adminPassword,
            @Value("${app.security.viewer-password}") String viewerPassword) {
        if (adminPassword.length() < 12 || viewerPassword.length() < 12
                || adminPassword.startsWith("CHANGE_ME") || viewerPassword.startsWith("CHANGE_ME")
                || adminPassword.equals(viewerPassword)
                || adminPassword.getBytes(StandardCharsets.UTF_8).length > 72
                || viewerPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Set distinct ADMIN_PASSWORD and VIEWER_PASSWORD (minimum 12 characters)");
        }
        adminHash = passwords.encode(adminPassword);
        viewerHash = passwords.encode(viewerPassword);
        encoder = NimbusJwtEncoder.withSecretKey(key).build();
    }

    @PostMapping("/login")
    @SecurityRequirements
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        boolean admin = "admin".equals(request.username());
        boolean viewer = "viewer".equals(request.username());
        // Perform a password check even for unknown users.
        boolean valid = request.password().getBytes(StandardCharsets.UTF_8).length <= 72
                && passwords.matches(request.password(), admin ? adminHash : viewerHash);
        if ((!admin && !viewer) || !valid) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("https://locates-lite.local").subject(request.username())
                .audience(List.of("locates-lite-api"))
                .issuedAt(now).expiresAt(now.plusSeconds(1800))
                .claim("scope", admin ? "read write" : "read").build();
        String token = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", 1800);
    }

    public record LoginRequest(@NotBlank @Size(max = 64) String username,
                               @NotBlank @Size(max = 72) String password) {}
    public record TokenResponse(String accessToken, String tokenType, long expiresIn) {}
}
