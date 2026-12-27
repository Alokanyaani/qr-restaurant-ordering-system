package com.qrrestaurant.dto;

import jakarta.validation.constraints.*;

public final class TableDtos {
    private TableDtos() {}
    public record TableRequest(@NotBlank @Size(max = 20) String tableNumber, Boolean active) {}
    public record TableResponse(Long id, String tableNumber, boolean active, String qrIdentifier, String qrUrl,
                                long activeSessions) {}
}
