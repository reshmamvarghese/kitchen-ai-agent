package com.travellersfoodbox.kitchen.service;

import com.travellersfoodbox.kitchen.dto.MenuItemResponse;
import com.travellersfoodbox.kitchen.dto.MenuResponse;
import com.travellersfoodbox.kitchen.exception.BusinessRuleException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class MenuService {

    private final Map<String, MenuItemResponse> itemsByNormalizedName;

    public MenuService() {
        Map<String, MenuItemResponse> items = new LinkedHashMap<>();
        add(items, "Chicken Roll", "120.00");
        add(items, "Chapathi", "15.00");
        add(items, "Ghee Rice", "60.00");
        add(items, "Veg Curry", "50.00");
        add(items, "Chicken Curry", "80.00");
        this.itemsByNormalizedName = Collections.unmodifiableMap(new LinkedHashMap<>(items));
    }

    public MenuResponse getMenu() {
        return new MenuResponse(List.copyOf(itemsByNormalizedName.values()));
    }

    public MenuItemResponse findAvailableItem(String itemName) {
        MenuItemResponse item = itemsByNormalizedName.get(normalize(itemName));
        if (item == null) {
            throw new BusinessRuleException("Menu item not found: " + itemName);
        }
        if (!item.available()) {
            throw new BusinessRuleException("Menu item is currently sold out: " + item.name());
        }
        return item;
    }

    private static void add(Map<String, MenuItemResponse> target, String name, String price) {
        target.put(normalize(name), new MenuItemResponse(name, new BigDecimal(price), true));
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
