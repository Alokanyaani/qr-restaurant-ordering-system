package com.qrrestaurant.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;

public final class PublicDtos {
    private PublicDtos() {}
    public record RestaurantView(String name, String slug, String description, String logoUrl, String address,
                                 String phone, String currency, java.math.BigDecimal taxPercent) {}
    public record PublicMenu(RestaurantView restaurant, List<MenuDtos.CategoryResponse> categories,
                             List<MenuDtos.ItemResponse> items) {}
    public record CreateSessionRequest(@NotBlank String slug, @NotBlank String tableQr) {}
    public record SessionResponse(Long sessionId, String sessionToken, boolean recovered, String restaurantSlug,
                                  String restaurantName, Long tableId, String tableNumber, Instant expiresAt) {}
}
