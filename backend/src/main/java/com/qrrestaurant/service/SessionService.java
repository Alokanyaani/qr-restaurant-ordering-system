package com.qrrestaurant.service;

import com.qrrestaurant.config.AppProperties;
import com.qrrestaurant.dto.PublicDtos.SessionResponse;
import com.qrrestaurant.entity.CustomerSession;
import com.qrrestaurant.entity.Restaurant;
import com.qrrestaurant.entity.RestaurantTable;
import com.qrrestaurant.exception.ApiException;
import com.qrrestaurant.repository.CustomerSessionRepository;
import com.qrrestaurant.repository.RestaurantRepository;
import com.qrrestaurant.repository.RestaurantTableRepository;
import com.qrrestaurant.util.TokenUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Core rule: scanning a table QR NEVER reuses someone else's session. Every scan creates a new session,
 * unless the SAME browser presents its own valid token (recovery), which is checked against the same table.
 */
@Service
public class SessionService {
    private final CustomerSessionRepository sessions;
    private final RestaurantRepository restaurants;
    private final RestaurantTableRepository tables;
    private final AppProperties props;

    public SessionService(CustomerSessionRepository sessions, RestaurantRepository restaurants,
                          RestaurantTableRepository tables, AppProperties props) {
        this.sessions = sessions; this.restaurants = restaurants; this.tables = tables; this.props = props;
    }

    @Transactional
    public SessionResponse startOrRecover(String slug, String tableQr, String existingToken) {
        Restaurant r = restaurants.findBySlug(slug).filter(Restaurant::isActive)
                .orElseThrow(() -> ApiException.notFound("Restaurant"));
        RestaurantTable t = tables.findByQrIdentifierAndRestaurantId(tableQr, r.getId()).filter(RestaurantTable::isActive)
                .orElseThrow(() -> ApiException.notFound("Table"));

        if (existingToken != null && !existingToken.isBlank()) {
            var existing = sessions.findBySessionTokenHash(TokenUtil.sha256Hex(existingToken))
                    .filter(s -> isUsable(s) && s.getTableId().equals(t.getId()));
            if (existing.isPresent()) {
                CustomerSession s = existing.get();
                return view(s, existingToken, true, r, t);
            }
        }
        String raw = TokenUtil.newToken();
        CustomerSession s = new CustomerSession();
        s.setSessionTokenHash(TokenUtil.sha256Hex(raw));
        s.setRestaurantId(r.getId()); s.setTableId(t.getId());
        s.setExpiresAt(Instant.now().plus(props.customerSessionHours(), ChronoUnit.HOURS));
        return view(sessions.save(s), raw, false, r, t);
    }

    /** Resolves a token to its session or fails with 404 (never reveals whether another session exists). */
    public CustomerSession require(String token) {
        if (token == null || token.isBlank()) throw ApiException.notFound("Session");
        return sessions.findBySessionTokenHash(TokenUtil.sha256Hex(token)).filter(this::isUsable)
                .orElseThrow(() -> ApiException.notFound("Session"));
    }

    public SessionResponse describe(Long sessionId, String token) {
        CustomerSession s = require(token);
        if (!s.getId().equals(sessionId)) throw ApiException.notFound("Session");
        Restaurant r = restaurants.findById(s.getRestaurantId()).orElseThrow(() -> ApiException.notFound("Session"));
        RestaurantTable t = tables.findById(s.getTableId()).orElseThrow(() -> ApiException.notFound("Session"));
        return view(s, token, true, r, t);
    }

    private boolean isUsable(CustomerSession s) {
        return "ACTIVE".equals(s.getStatus()) && s.getExpiresAt().isAfter(Instant.now());
    }

    private SessionResponse view(CustomerSession s, String token, boolean recovered, Restaurant r, RestaurantTable t) {
        return new SessionResponse(s.getId(), token, recovered, r.getSlug(), r.getName(), t.getId(),
                t.getTableNumber(), s.getExpiresAt());
    }
}
