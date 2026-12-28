package com.locateslite.shipment;

import com.locateslite.shipment.security.AuthController;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class JwtSecurityTest {
    @Test
    void tokensContainScopesAndRejectInvalidCredentials() {
        var key = new SecretKeySpec("test-key-only-12345678901234567890123456".getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        var auth = new AuthController(key, "admin-test-pass-123", "viewer-test-pass-123");
        var decoder = org.springframework.security.oauth2.jwt.NimbusJwtDecoder.withSecretKey(key).build();
        var admin = auth.login(new AuthController.LoginRequest("admin", "admin-test-pass-123"));
        var viewer = auth.login(new AuthController.LoginRequest("viewer", "viewer-test-pass-123"));
        assertEquals("read write", decoder.decode(admin.accessToken()).getClaimAsString("scope"));
        assertEquals("read", decoder.decode(viewer.accessToken()).getClaimAsString("scope"));
        assertEquals("https://locates-lite.local", decoder.decode(admin.accessToken()).getClaimAsString("iss"));
        assertThrows(ResponseStatusException.class, () -> auth.login(new AuthController.LoginRequest("admin", "wrong")));
        assertThrows(JwtException.class, () -> decoder.decode(admin.accessToken() + "invalid"));
    }
}
