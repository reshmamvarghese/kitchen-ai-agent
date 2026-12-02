package com.travellersfoodbox.kitchen.dto;

import java.math.BigDecimal;

public record MenuItemResponse(String name, BigDecimal price, boolean available) {
}
