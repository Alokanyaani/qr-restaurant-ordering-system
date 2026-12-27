package com.qrrestaurant.service;

import com.qrrestaurant.config.AppProperties;
import com.qrrestaurant.dto.AuthDtos.*;
import com.qrrestaurant.entity.*;
import com.qrrestaurant.exception.ApiException;
import com.qrrestaurant.repository.*;
import com.qrrestaurant.security.JwtService;
import com.qrrestaurant.util.TokenUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AuthService {
    private final OwnerRepository owners;
    private final RestaurantRepository restaurants;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AppProperties props;

    public AuthService(OwnerRepository owners, RestaurantRepository restaurants, RefreshTokenRepository refreshTokens,
                       PasswordEncoder encoder, JwtService jwt, AppProperties props) {
        this.owners = owners; this.restaurants = restaurants; this.refreshTokens = refreshTokens;
        this.encoder = encoder; this.jwt = jwt; this.props = props;
    }

    @Transactional
    public AuthResponse register(RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (owners.existsByEmailIgnoreCase(email)) throw ApiException.conflict("An account with this email already exists");
        Owner o = new Owner();
        o.setEmail(email); o.setFullName(r.fullName().trim()); o.setPhone(r.phone());
        o.setPasswordHash(encoder.encode(r.password())); o.setRole(Role.RESTAURANT_OWNER);
        o = owners.save(o);

        Restaurant rest = new Restaurant();
        rest.setOwnerId(o.getId()); rest.setName(r.restaurantName().trim()); rest.setSlug(uniqueSlug(r.restaurantName()));
        rest = restaurants.save(rest);
        return issue(o, rest);
    }

    @Transactional
    public AuthResponse login(LoginRequest r) {
        Owner o = owners.findByEmailIgnoreCase(r.email().trim()).orElse(null);
        // Same message for unknown email and wrong password: no account enumeration.
        if (o == null || !o.isActive() || !encoder.matches(r.password(), o.getPasswordHash()))
            throw ApiException.unauthorized("Invalid email or password");
        return issue(o, restaurants.findByOwnerId(o.getId()).orElse(null));
    }

    @Transactional
    public AuthResponse refresh(String token) {
        RefreshToken t = refreshTokens.findByTokenHash(TokenUtil.sha256Hex(token))
                .orElseThrow(() -> ApiException.unauthorized("Invalid refresh token"));
        if (t.isRevoked() || t.getExpiresAt().isBefore(Instant.now())) throw ApiException.unauthorized("Invalid refresh token");
        t.setRevoked(true); // rotation: each refresh token is single-use
        Owner o = owners.findById(t.getOwnerId()).filter(Owner::isActive)
                .orElseThrow(() -> ApiException.unauthorized("Invalid refresh token"));
        return issue(o, restaurants.findByOwnerId(o.getId()).orElse(null));
    }

    @Transactional
    public void logout(String token) {
        refreshTokens.findByTokenHash(TokenUtil.sha256Hex(token)).ifPresent(t -> t.setRevoked(true));
    }

    private AuthResponse issue(Owner o, Restaurant rest) {
        String access = jwt.createAccessToken(o.getId(), rest == null ? null : rest.getId(), o.getRole(), o.getEmail());
        String refreshRaw = TokenUtil.newToken();
        RefreshToken rt = new RefreshToken();
        rt.setOwnerId(o.getId()); rt.setTokenHash(TokenUtil.sha256Hex(refreshRaw));
        rt.setExpiresAt(Instant.now().plus(props.jwt().refreshDays(), ChronoUnit.DAYS));
        refreshTokens.save(rt);
        return new AuthResponse(access, refreshRaw, jwt.accessSeconds(),
                new UserInfo(o.getId(), o.getFullName(), o.getEmail(), o.getRole().name()),
                rest == null ? null : new RestaurantInfo(rest.getId(), rest.getName(), rest.getSlug()));
    }

    private String uniqueSlug(String name) {
        String base = TokenUtil.slugify(name), slug = base;
        int i = 2;
        while (restaurants.existsBySlug(slug)) slug = base + "-" + i++;
        return slug;
    }
}
