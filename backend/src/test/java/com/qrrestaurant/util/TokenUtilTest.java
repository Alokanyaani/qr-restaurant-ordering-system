package com.qrrestaurant.util;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class TokenUtilTest {
    @Test void tokensAreUniqueAcrossManyScans() {
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 10_000; i++) assertTrue(seen.add(TokenUtil.newToken()));
    }
    @Test void tokensHaveEnoughEntropy() { assertTrue(TokenUtil.newToken().length() >= 43); }
    @Test void hashIsStableAndNotTheToken() {
        String t = TokenUtil.newToken();
        assertEquals(TokenUtil.sha256Hex(t), TokenUtil.sha256Hex(t));
        assertNotEquals(t, TokenUtil.sha256Hex(t));
        assertEquals(64, TokenUtil.sha256Hex(t).length());
    }
    @Test void slugify() {
        assertEquals("royal-dine", TokenUtil.slugify("  Royal Dine! "));
        assertEquals("restaurant", TokenUtil.slugify("!!!"));
    }
}
