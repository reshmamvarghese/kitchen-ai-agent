package com.travellersfoodbox.kitchen.controller;

import com.travellersfoodbox.kitchen.dto.MenuResponse;
import com.travellersfoodbox.kitchen.service.MenuService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tools")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/menu")
    public MenuResponse getMenu() {
        return menuService.getMenu();
    }
}
