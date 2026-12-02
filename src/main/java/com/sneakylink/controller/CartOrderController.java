package com.sneakylink.controller;

import com.sneakylink.dto.*;
import com.sneakylink.model.*;
import com.sneakylink.service.AuthService;
import com.sneakylink.service.CartAndFulfillmentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CartOrderController {

    private final CartAndFulfillmentService service;
    private final AuthService authService;

    public CartOrderController(CartAndFulfillmentService service, AuthService authService) {
        this.service = service;
        this.authService = authService;
    }

    @GetMapping("/cart")
    public List<CartItem> getCart(HttpSession session) {
        return service.getCart(session.getId());
    }

    @PostMapping("/cart/items")
    public List<CartItem> addItem(@Valid @RequestBody CartItemRequest req, HttpSession session) {
        return service.addOrIncrementItem(session.getId(), req);
    }

    @PatchMapping("/cart/items/{itemId}")
    public List<CartItem> updateItem(@PathVariable Long itemId,
                                     @RequestBody Map<String, Integer> body,
                                     HttpSession session) {
        int qty = body.getOrDefault("quantity", 1);
        return service.updateQuantity(session.getId(), itemId, qty);
    }

    @DeleteMapping("/cart/items/{itemId}")
    public List<CartItem> deleteItem(@PathVariable Long itemId, HttpSession session) {
        return service.removeItem(session.getId(), itemId);
    }

    @GetMapping("/fulfillment/options")
    public List<FulfillmentOptionDto> fulfillmentOptions() {
        return service.generateDynamicFulfillmentOptions();
    }

    @PostMapping("/orders/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderRecord checkout(@Valid @RequestBody CheckoutRequest req, HttpSession session) {
        return service.checkout(session.getId(), req);
    }

    @GetMapping("/orders")
    public List<OrderRecord> orders(HttpSession session) {
        if (authService.isManager(session)) {
            return service.getAllOrders();
        }
        return service.getOrdersForSession(session.getId());
    }
}
