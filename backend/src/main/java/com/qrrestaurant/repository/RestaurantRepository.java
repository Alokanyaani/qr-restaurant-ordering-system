package com.qrrestaurant.repository;

import com.qrrestaurant.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    Optional<Restaurant> findBySlug(String slug);
    Optional<Restaurant> findByOwnerId(Long ownerId);
    boolean existsBySlug(String slug);
}
