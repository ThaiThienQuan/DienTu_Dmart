package com.dmart.dmart.controller;

import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;


@Controller
public class HomeController {
    private static final Set<String> PAGES = Set.of(
            "index", "products", "product-detail", "cart", "checkout", "history",
            "admin-orders", "admin-products", "admin-categories", "admin-manufactures",
            "admin-accounts", "admin-comments", "login", "register", "profile");

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/{page}.html")
    public String page(@PathVariable String page) {
        if (!PAGES.contains(page)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return page;
    }
}
