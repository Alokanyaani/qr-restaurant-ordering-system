package com.qrrestaurant.controller;

import com.qrrestaurant.dto.MenuDtos.*;
import com.qrrestaurant.security.CurrentUser;
import com.qrrestaurant.service.MenuService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/owner")
@PreAuthorize("hasAnyRole('RESTAURANT_OWNER','RESTAURANT_MANAGER')")
public class OwnerMenuController {
    private final MenuService menu;
    public OwnerMenuController(MenuService menu) { this.menu = menu; }

    @GetMapping("/menu") public List<ItemResponse> items() { return menu.listItems(CurrentUser.restaurantId()); }
    @PostMapping("/menu") @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse create(@Valid @RequestBody ItemRequest r) { return menu.createItem(CurrentUser.restaurantId(), r); }
    @PutMapping("/menu/{id}")
    public ItemResponse update(@PathVariable Long id, @Valid @RequestBody ItemRequest r) { return menu.updateItem(CurrentUser.restaurantId(), id, r); }
    @DeleteMapping("/menu/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { menu.deleteItem(CurrentUser.restaurantId(), id); }

    @GetMapping("/categories") public List<CategoryResponse> categories() { return menu.listCategories(CurrentUser.restaurantId()); }
    @PostMapping("/categories") @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest r) { return menu.createCategory(CurrentUser.restaurantId(), r); }
    @PutMapping("/categories/{id}")
    public CategoryResponse updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest r) { return menu.updateCategory(CurrentUser.restaurantId(), id, r); }
    @DeleteMapping("/categories/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) { menu.deleteCategory(CurrentUser.restaurantId(), id); }
}
