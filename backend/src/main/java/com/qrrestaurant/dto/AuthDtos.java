package com.qrrestaurant.dto;

import jakarta.validation.constraints.*;

public final class AuthDtos {
    private AuthDtos() {}
    public static final String PASSWORD_RULE = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$";

    public record RegisterRequest(
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Email @Size(max = 190) String email,
        @NotBlank @Pattern(regexp = PASSWORD_RULE, message = "Password must be 8-72 characters with at least one letter and one digit") String password,
        @Size(max = 20) String phone,
        @NotBlank @Size(max = 150) String restaurantName) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record UserInfo(Long id, String fullName, String email, String role) {}
    public record RestaurantInfo(Long id, String name, String slug) {}
    public record AuthResponse(String accessToken, String refreshToken, int expiresInSeconds,
                               UserInfo user, RestaurantInfo restaurant) {}
}
