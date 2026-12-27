package com.qrrestaurant.controller;

import com.qrrestaurant.dto.TableDtos.*;
import com.qrrestaurant.security.CurrentUser;
import com.qrrestaurant.service.TableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/owner/tables")
@PreAuthorize("hasAnyRole('RESTAURANT_OWNER','RESTAURANT_MANAGER')")
public class OwnerTableController {
    private final TableService tables;
    public OwnerTableController(TableService tables) { this.tables = tables; }

    @GetMapping public List<TableResponse> list() { return tables.list(CurrentUser.restaurantId()); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public TableResponse create(@Valid @RequestBody TableRequest r) { return tables.create(CurrentUser.restaurantId(), r); }
    @PutMapping("/{id}")
    public TableResponse update(@PathVariable Long id, @Valid @RequestBody TableRequest r) { return tables.update(CurrentUser.restaurantId(), id, r); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { tables.delete(CurrentUser.restaurantId(), id); }

    @GetMapping(value = "/{id}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qr(@PathVariable Long id, @RequestParam(defaultValue = "512") int size) {
        byte[] png = tables.qrPng(CurrentUser.restaurantId(), id, size);
        return ResponseEntity.ok().header(HttpHeaders.CACHE_CONTROL, "private, max-age=300").body(png);
    }
}
