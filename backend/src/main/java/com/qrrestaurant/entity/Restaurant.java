package com.qrrestaurant.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.Instant;

@Entity @Table(name = "restaurants") @Getter @Setter
public class Restaurant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "owner_id", nullable = false) private Long ownerId;
    @Column(nullable = false) private String name;
    @Column(nullable = false, unique = true) private String slug;
    private String description;
    @Column(name = "logo_url") private String logoUrl;
    private String address;
    private String phone;
    @Column(nullable = false, length = 3) private String currency = "INR";
    @Column(name = "tax_percent", nullable = false) private BigDecimal taxPercent = new BigDecimal("5.00");
    @Column(nullable = false) private boolean active = true;
    @CreationTimestamp @Column(name = "created_at", updatable = false) private Instant createdAt;
    @UpdateTimestamp @Column(name = "updated_at") private Instant updatedAt;
}
