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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Multiple customers scanning the SAME table QR must each get an independent session. */
class SessionServiceTest {
    private final Map<String, CustomerSession> byHash = new HashMap<>();
    private final AtomicLong ids = new AtomicLong(1000);
    private SessionService service;

    @BeforeEach void setUp() {
        CustomerSessionRepository sessions = mock(CustomerSessionRepository.class);
        RestaurantRepository restaurants = mock(RestaurantRepository.class);
        RestaurantTableRepository tables = mock(RestaurantTableRepository.class);

        Restaurant r = new Restaurant(); r.setId(1L); r.setSlug("royal-dine"); r.setName("Royal Dine");
        RestaurantTable t5 = new RestaurantTable(); t5.setId(5L); t5.setRestaurantId(1L); t5.setTableNumber("5"); t5.setQrIdentifier("qr5");
        RestaurantTable t6 = new RestaurantTable(); t6.setId(6L); t6.setRestaurantId(1L); t6.setTableNumber("6"); t6.setQrIdentifier("qr6");
        when(restaurants.findBySlug("royal-dine")).thenReturn(Optional.of(r));
        when(tables.findByQrIdentifierAndRestaurantId("qr5", 1L)).thenReturn(Optional.of(t5));
        when(tables.findByQrIdentifierAndRestaurantId("qr6", 1L)).thenReturn(Optional.of(t6));
        when(sessions.save(any())).thenAnswer(inv -> {
            CustomerSession s = inv.getArgument(0); s.setId(ids.incrementAndGet()); byHash.put(s.getSessionTokenHash(), s); return s; });
        when(sessions.findBySessionTokenHash(any())).thenAnswer(inv -> Optional.ofNullable(byHash.get(inv.<String>getArgument(0))));

        service = new SessionService(sessions, restaurants, tables,
                new AppProperties(new AppProperties.Jwt("x".repeat(32), 15, 7), "http://x", "http://x", 12, "./u"));
    }

    @Test void threeCustomersAtTableFiveGetThreeIndependentSessions() {
        SessionResponse a = service.startOrRecover("royal-dine", "qr5", null);
        SessionResponse b = service.startOrRecover("royal-dine", "qr5", null);
        SessionResponse c = service.startOrRecover("royal-dine", "qr5", null);
        assertEquals(3, Set.of(a.sessionId(), b.sessionId(), c.sessionId()).size());
        assertEquals(3, Set.of(a.sessionToken(), b.sessionToken(), c.sessionToken()).size());
        assertTrue(List.of(a, b, c).stream().allMatch(s -> s.tableId() == 5L && !s.recovered()));
    }

    @Test void ownBrowserRecoversOwnSessionOnly() {
        SessionResponse a = service.startOrRecover("royal-dine", "qr5", null);
        SessionResponse again = service.startOrRecover("royal-dine", "qr5", a.sessionToken());
        assertTrue(again.recovered()); assertEquals(a.sessionId(), again.sessionId());
        SessionResponse b = service.startOrRecover("royal-dine", "qr5", null);
        assertNotEquals(a.sessionId(), b.sessionId());
    }

    @Test void tokenFromAnotherTableIsNotRecovered() {
        SessionResponse a = service.startOrRecover("royal-dine", "qr5", null);
        SessionResponse other = service.startOrRecover("royal-dine", "qr6", a.sessionToken());
        assertFalse(other.recovered()); assertNotEquals(a.sessionId(), other.sessionId()); assertEquals(6L, other.tableId());
    }

    @Test void expiredSessionIsNotRecoveredOrAccepted() {
        SessionResponse a = service.startOrRecover("royal-dine", "qr5", null);
        byHash.get(TokenUtil.sha256Hex(a.sessionToken())).setExpiresAt(Instant.now().minusSeconds(5));
        assertFalse(service.startOrRecover("royal-dine", "qr5", a.sessionToken()).recovered());
        assertThrows(ApiException.class, () -> service.require(a.sessionToken()));
    }

    @Test void sessionCannotBeReadWithAnotherSessionsToken() {
        SessionResponse a = service.startOrRecover("royal-dine", "qr5", null);
        SessionResponse b = service.startOrRecover("royal-dine", "qr5", null);
        assertThrows(ApiException.class, () -> service.describe(a.sessionId(), b.sessionToken()));
        assertEquals(a.sessionId(), service.describe(a.sessionId(), a.sessionToken()).sessionId());
    }

    @Test void unknownTableOrRestaurantRejected() {
        assertThrows(ApiException.class, () -> service.startOrRecover("royal-dine", "nope", null));
        assertThrows(ApiException.class, () -> service.startOrRecover("ghost", "qr5", null));
    }
}
