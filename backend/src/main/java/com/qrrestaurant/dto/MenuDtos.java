package com.qrrestaurant.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public final class MenuDtos {
    private MenuDtos() {}
    public record CategoryRequest(@NotBlank @Size(max = 100) String name, @Min(0) Integer sortOrder) {}
    public record CategoryResponse(Long id, String name, int sortOrder) {}
    public record ItemRequest(
        Long categoryId,
        @NotBlank @Size(max = 150) String name,
        @Size(max = 1000) String description,
        @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal price,
        @NotNull Boolean veg,
        @Size(max = 500) String imageUrl,
        Boolean available) {}
    public record ItemResponse(Long id, Long categoryId, String name, String description, BigDecimal price,
                               boolean veg, String imageUrl, boolean available) {}
}
