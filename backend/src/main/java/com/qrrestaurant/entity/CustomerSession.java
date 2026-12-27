package com.qrrestaurant.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.time.Instant;

@Entity @Table(name = "customer_sessions") @Getter @Setter
public class CustomerSession {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "session_token_hash", nullable = false, unique = true, length = 64) private String sessionTokenHash;
    @Column(name = "restaurant_id", nullable = false) private Long restaurantId;
    @Column(name = "table_id", nullable = false) private Long tableId;
    @Column(nullable = false) private String status = "ACTIVE";
    @CreationTimestamp @Column(name = "created_at", updatable = false) private Instant createdAt;
    @Column(name = "expires_at", nullable = false) private Instant expiresAt;
}
