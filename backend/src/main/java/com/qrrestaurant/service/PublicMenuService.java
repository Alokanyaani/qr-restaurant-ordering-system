package com.qrrestaurant.service;

import com.qrrestaurant.dto.MenuDtos.*;
import com.qrrestaurant.dto.PublicDtos.*;
import com.qrrestaurant.entity.Restaurant;
import com.qrrestaurant.exception.ApiException;
import com.qrrestaurant.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PublicMenuService {
    private final RestaurantRepository restaurants;
    private final MenuService menu;
    public PublicMenuService(RestaurantRepository restaurants, MenuService menu) { this.restaurants = restaurants; this.menu = menu; }

    public PublicMenu menuFor(String slug) {
        Restaurant r = restaurants.findBySlug(slug).filter(Restaurant::isActive).orElseThrow(() -> ApiException.notFound("Restaurant"));
        List<CategoryResponse> cats = menu.listCategories(r.getId());
        List<ItemResponse> items = menu.listItems(r.getId());
        return new PublicMenu(new RestaurantView(r.getName(), r.getSlug(), r.getDescription(), r.getLogoUrl(),
                r.getAddress(), r.getPhone(), r.getCurrency(), r.getTaxPercent()), cats, items);
    }
}
