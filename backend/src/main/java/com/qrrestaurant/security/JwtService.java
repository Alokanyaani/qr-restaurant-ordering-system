package com.qrrestaurant.security;

import com.qrrestaurant.config.AppProperties;
import com.qrrestaurant.entity.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtService {
    private final SecretKey key;
    private final int accessMinutes;

    public JwtService(AppProperties props) {
        byte[] bytes = props.jwt().secret().getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) throw new IllegalStateException("JWT_SECRET must be at least 32 bytes");
        this.key = Keys.hmacShaKeyFor(bytes);
        this.accessMinutes = props.jwt().accessMinutes();
    }

    public String createAccessToken(Long ownerId, Long restaurantId, Role role, String email) {
        Instant now = Instant.now();
        var b = Jwts.builder().subject(String.valueOf(ownerId)).claim("role", role.name()).claim("email", email)
                .issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(accessMinutes * 60L)));
        if (restaurantId != null) b.claim("rid", restaurantId);
        return b.signWith(key).compact();
    }

    public int accessSeconds() { return accessMinutes * 60; }

    public Optional<AuthPrincipal> parse(String token) {
        try {
            Claims c = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            Number rid = c.get("rid", Number.class);
            return Optional.of(new AuthPrincipal(Long.valueOf(c.getSubject()), rid == null ? null : rid.longValue(),
                    Role.valueOf(c.get("role", String.class)), c.get("email", String.class)));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
