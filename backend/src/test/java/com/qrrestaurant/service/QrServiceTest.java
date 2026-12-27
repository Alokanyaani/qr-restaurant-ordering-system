package com.qrrestaurant.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QrServiceTest {
    @Test void producesPngBytes() {
        byte[] png = new QrService().png("https://example.com/r/royal-dine/t/abc", 256);
        assertTrue(png.length > 100);
        assertEquals((byte) 0x89, png[0]); assertEquals((byte) 'P', png[1]);
    }
}
