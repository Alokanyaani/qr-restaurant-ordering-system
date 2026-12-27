package com.qrrestaurant.security;

import com.qrrestaurant.exception.ApiException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUser {
    private CurrentUser() {}
    public static AuthPrincipal get() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !(a.getPrincipal() instanceof AuthPrincipal p)) {
            throw ApiException.unauthorized("Not authenticated");
        }
        return p;
    }
    /** The restaurant every owner/staff query must be scoped to. */
    public static Long restaurantId() {
        Long id = get().restaurantId();
        if (id == null) throw new ApiException(org.springframework.http.HttpStatus.FORBIDDEN, "No restaurant assigned");
        return id;
    }
}
