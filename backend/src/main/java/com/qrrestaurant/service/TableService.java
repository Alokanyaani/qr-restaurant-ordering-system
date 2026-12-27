package com.qrrestaurant.service;

import com.qrrestaurant.config.AppProperties;
import com.qrrestaurant.dto.TableDtos.*;
import com.qrrestaurant.entity.Restaurant;
import com.qrrestaurant.entity.RestaurantTable;
import com.qrrestaurant.exception.ApiException;
import com.qrrestaurant.repository.CustomerSessionRepository;
import com.qrrestaurant.repository.RestaurantRepository;
import com.qrrestaurant.repository.RestaurantTableRepository;
import com.qrrestaurant.util.TokenUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
public class TableService {
    private final RestaurantTableRepository tables;
    private final RestaurantRepository restaurants;
    private final CustomerSessionRepository sessions;
    private final QrService qr;
    private final AppProperties props;

    public TableService(RestaurantTableRepository tables, RestaurantRepository restaurants,
                        CustomerSessionRepository sessions, QrService qr, AppProperties props) {
        this.tables = tables; this.restaurants = restaurants; this.sessions = sessions; this.qr = qr; this.props = props;
    }

    public List<TableResponse> list(Long rid) {
        Restaurant r = restaurant(rid);
        return tables.findByRestaurantIdOrderByTableNumberAsc(rid).stream().map(t -> toDto(r, t)).toList();
    }

    @Transactional
    public TableResponse create(Long rid, TableRequest req) {
        String number = req.tableNumber().trim();
        if (tables.existsByRestaurantIdAndTableNumber(rid, number)) throw ApiException.conflict("Table number already exists");
        RestaurantTable t = new RestaurantTable();
        t.setRestaurantId(rid); t.setTableNumber(number);
        // Unpredictable identifier, so people cannot enumerate tables by guessing URLs.
        t.setQrIdentifier(TokenUtil.newToken().substring(0, 22));
        t.setActive(req.active() == null || req.active());
        return toDto(restaurant(rid), tables.save(t));
    }

    @Transactional
    public TableResponse update(Long rid, Long id, TableRequest req) {
        RestaurantTable t = find(rid, id);
        String number = req.tableNumber().trim();
        if (!number.equals(t.getTableNumber()) && tables.existsByRestaurantIdAndTableNumber(rid, number))
            throw ApiException.conflict("Table number already exists");
        t.setTableNumber(number);
        if (req.active() != null) t.setActive(req.active());
        return toDto(restaurant(rid), t);
    }

    @Transactional
    public void delete(Long rid, Long id) {
        RestaurantTable t = find(rid, id);
        if (sessions.existsByTableId(t.getId()))
            throw ApiException.conflict("This table has customer history. Deactivate it instead of deleting.");
        tables.delete(t);
    }

    public byte[] qrPng(Long rid, Long id, int size) {
        return qr.png(qrUrl(restaurant(rid), find(rid, id)), Math.max(128, Math.min(size, 1024)));
    }

    private RestaurantTable find(Long rid, Long id) {
        return tables.findByIdAndRestaurantId(id, rid).orElseThrow(() -> ApiException.notFound("Table"));
    }
    private Restaurant restaurant(Long rid) {
        return restaurants.findById(rid).orElseThrow(() -> ApiException.notFound("Restaurant"));
    }
    private String qrUrl(Restaurant r, RestaurantTable t) {
        return props.frontendBaseUrl() + "/r/" + r.getSlug() + "/t/" + t.getQrIdentifier();
    }
    private TableResponse toDto(Restaurant r, RestaurantTable t) {
        long active = sessions.findByTableIdAndStatus(t.getId(), "ACTIVE").stream()
                .filter(s -> s.getExpiresAt().isAfter(Instant.now())).count();
        return new TableResponse(t.getId(), t.getTableNumber(), t.isActive(), t.getQrIdentifier(), qrUrl(r, t), active);
    }
}
