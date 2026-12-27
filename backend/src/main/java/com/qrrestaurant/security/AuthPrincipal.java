package com.qrrestaurant.security;

import com.qrrestaurant.entity.Role;

public record AuthPrincipal(Long ownerId, Long restaurantId, Role role, String email) {}
