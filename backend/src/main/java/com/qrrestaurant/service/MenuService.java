package com.qrrestaurant.service;

import com.qrrestaurant.dto.MenuDtos.*;
import com.qrrestaurant.entity.MenuCategory;
import com.qrrestaurant.entity.MenuItem;
import com.qrrestaurant.exception.ApiException;
import com.qrrestaurant.repository.MenuCategoryRepository;
import com.qrrestaurant.repository.MenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** Every method takes restaurantId from the authenticated principal; nothing is looked up by id alone. */
@Service
public class MenuService {
    private final MenuCategoryRepository categories;
    private final MenuItemRepository items;

    public MenuService(MenuCategoryRepository categories, MenuItemRepository items) {
        this.categories = categories; this.items = items;
    }

    public List<CategoryResponse> listCategories(Long rid) {
        return categories.findByRestaurantIdOrderBySortOrderAscNameAsc(rid).stream().map(MenuService::toDto).toList();
    }

    @Transactional
    public CategoryResponse createCategory(Long rid, CategoryRequest r) {
        if (categories.existsByRestaurantIdAndNameIgnoreCase(rid, r.name().trim()))
            throw ApiException.conflict("Category already exists");
        MenuCategory c = new MenuCategory();
        c.setRestaurantId(rid); c.setName(r.name().trim()); c.setSortOrder(r.sortOrder() == null ? 0 : r.sortOrder());
        return toDto(categories.save(c));
    }

    @Transactional
    public CategoryResponse updateCategory(Long rid, Long id, CategoryRequest r) {
        MenuCategory c = categories.findByIdAndRestaurantId(id, rid).orElseThrow(() -> ApiException.notFound("Category"));
        c.setName(r.name().trim());
        if (r.sortOrder() != null) c.setSortOrder(r.sortOrder());
        return toDto(c);
    }

    @Transactional
    public void deleteCategory(Long rid, Long id) {
        MenuCategory c = categories.findByIdAndRestaurantId(id, rid).orElseThrow(() -> ApiException.notFound("Category"));
        categories.delete(c); // items keep existing; FK is ON DELETE SET NULL
    }

    public List<ItemResponse> listItems(Long rid) {
        return items.findByRestaurantIdAndDeletedFalseOrderByNameAsc(rid).stream().map(MenuService::toDto).toList();
    }

    @Transactional
    public ItemResponse createItem(Long rid, ItemRequest r) {
        MenuItem i = new MenuItem();
        i.setRestaurantId(rid);
        apply(rid, i, r);
        return toDto(items.save(i));
    }

    @Transactional
    public ItemResponse updateItem(Long rid, Long id, ItemRequest r) {
        MenuItem i = items.findByIdAndRestaurantIdAndDeletedFalse(id, rid).orElseThrow(() -> ApiException.notFound("Menu item"));
        apply(rid, i, r);
        return toDto(i);
    }

    /** Soft delete: past order_items keep their snapshot and reference stays valid. */
    @Transactional
    public void deleteItem(Long rid, Long id) {
        MenuItem i = items.findByIdAndRestaurantIdAndDeletedFalse(id, rid).orElseThrow(() -> ApiException.notFound("Menu item"));
        i.setDeleted(true); i.setAvailable(false);
    }

    private void apply(Long rid, MenuItem i, ItemRequest r) {
        if (r.categoryId() != null) categories.findByIdAndRestaurantId(r.categoryId(), rid)
                .orElseThrow(() -> ApiException.badRequest("Unknown category"));
        i.setCategoryId(r.categoryId()); i.setName(r.name().trim()); i.setDescription(r.description());
        i.setPrice(r.price()); i.setVeg(r.veg()); i.setImageUrl(r.imageUrl());
        i.setAvailable(r.available() == null || r.available());
    }

    public static CategoryResponse toDto(MenuCategory c) { return new CategoryResponse(c.getId(), c.getName(), c.getSortOrder()); }
    public static ItemResponse toDto(MenuItem i) {
        return new ItemResponse(i.getId(), i.getCategoryId(), i.getName(), i.getDescription(), i.getPrice(),
                i.isVeg(), i.getImageUrl(), i.isAvailable());
    }
}
