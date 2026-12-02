package com.sneakylink.controller;

import com.sneakylink.dto.ShoeUpdateRequest;
import com.sneakylink.model.Shoe;
import com.sneakylink.service.AuthService;
import com.sneakylink.service.ShoeCatalogService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shoes")
public class CatalogController {

    private final ShoeCatalogService shoeCatalogService;
    private final AuthService authService;

    public CatalogController(ShoeCatalogService shoeCatalogService, AuthService authService) {
        this.shoeCatalogService = shoeCatalogService;
        this.authService = authService;
    }

    @GetMapping
    public List<Shoe> listShoes(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String colorway,
            @RequestParam(required = false) String material,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double size
    ) {
        return shoeCatalogService.findFilteredShoes(q, colorway, material, category, size);
    }

    @GetMapping("/metadata")
    public Map<String, Object> metadata() {
        return shoeCatalogService.getFilterMetadata();
    }

    @GetMapping("/{id}")
    public Shoe getOne(@PathVariable Long id) {
        return shoeCatalogService.getShoeById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Shoe createShoe(@Valid @RequestBody ShoeUpdateRequest req, HttpSession session) {
        requireManager(session);
        return shoeCatalogService.createShoe(req);
    }

    @PutMapping("/{id}")
    public Shoe updateShoe(@PathVariable Long id, @Valid @RequestBody ShoeUpdateRequest req, HttpSession session) {
        requireManager(session);
        return shoeCatalogService.updateShoe(id, req);
    }

    private void requireManager(HttpSession session) {
        if (!authService.isManager(session)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Manager role authentication required to modify footwear inventory.");
        }
    }
}
