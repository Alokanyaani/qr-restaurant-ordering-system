package com.qrrestaurant.security;

import com.qrrestaurant.config.AppProperties;
import com.qrrestaurant.entity.Role;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private static AppProperties props(String secret, int minutes) {
        return new AppProperties(new AppProperties.Jwt(secret, minutes, 7), "http://x", "http://x", 12, "./u");
    }
    private final JwtService jwt = new JwtService(props("0123456789abcdef0123456789abcdef-test", 15));

    @Test void roundTripKeepsRestaurantScope() {
        String t = jwt.createAccessToken(7L, 42L, Role.RESTAURANT_OWNER, "a@b.com");
        AuthPrincipal p = jwt.parse(t).orElseThrow();
        assertEquals(7L, p.ownerId()); assertEquals(42L, p.restaurantId()); assertEquals(Role.RESTAURANT_OWNER, p.role());
    }
    @Test void tamperedTokenRejected() {
        String t = jwt.createAccessToken(7L, 42L, Role.RESTAURANT_OWNER, "a@b.com");
        assertTrue(jwt.parse(t.substring(0, t.length() - 3) + "abc").isEmpty());
    }
    @Test void tokenSignedWithOtherSecretRejected() {
        JwtService other = new JwtService(props("another-secret-another-secret-another-secret", 15));
        assertTrue(jwt.parse(other.createAccessToken(1L, 1L, Role.WAITER, "x@y.z")).isEmpty());
    }
    @Test void expiredTokenRejected() {
        JwtService expired = new JwtService(props("0123456789abcdef0123456789abcdef-test", -1));
        assertTrue(jwt.parse(expired.createAccessToken(1L, 1L, Role.WAITER, "x@y.z")).isEmpty());
    }
    @Test void shortSecretRejected() {
        assertThrows(IllegalStateException.class, () -> new JwtService(props("short", 15)));
    }
    @Test void garbageRejected() { assertTrue(jwt.parse("not-a-jwt").isEmpty()); }
}
