package com.plantcare.controller;

import com.plantcare.dto.AddToCartRequest;
import com.plantcare.dto.CartActionRequest;
import com.plantcare.dto.CartResponse;
import com.plantcare.service.CartService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService carts;

    public CartController(CartService carts) {
        this.carts = carts;
    }

    @GetMapping
    public CartResponse get(HttpSession session) {
        return carts.view(session);
    }

    /** Replaces POST /cart/add/:id */
    @PostMapping("/items")
    public CartResponse add(@Valid @RequestBody AddToCartRequest req, HttpSession session) {
        return carts.add(session, req.productId(), req.qtyOrDefault());
    }

    /** Replaces POST /cart/update/:id  (body: {"action": "inc" | "dec" | "remove"}) */
    @PatchMapping("/items/{productId}")
    public CartResponse update(@PathVariable String productId,
                               @Valid @RequestBody CartActionRequest req, HttpSession session) {
        return carts.update(session, productId, req.action());
    }

    @DeleteMapping("/items/{productId}")
    public CartResponse remove(@PathVariable String productId, HttpSession session) {
        return carts.remove(session, productId);
    }

    @DeleteMapping
    public CartResponse clear(HttpSession session) {
        return carts.clear(session);
    }
}
