package com.qrrestaurant.repository;

import com.qrrestaurant.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    List<RestaurantTable> findByRestaurantIdOrderByTableNumberAsc(Long restaurantId);
    Optional<RestaurantTable> findByIdAndRestaurantId(Long id, Long restaurantId);
    Optional<RestaurantTable> findByQrIdentifierAndRestaurantId(String qr, Long restaurantId);
    boolean existsByRestaurantIdAndTableNumber(Long restaurantId, String tableNumber);
}
