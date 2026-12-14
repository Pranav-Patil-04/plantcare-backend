package com.plantcare.controller;

import com.plantcare.dto.CheckoutRequest;
import com.plantcare.dto.OrderResponse;
import com.plantcare.model.Order;
import com.plantcare.model.User;
import com.plantcare.service.CartService;
import com.plantcare.service.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** All endpoints here need a logged-in user (enforced in SecurityConfig). */
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;
    private final CartService carts;
    private final CurrentUser currentUser;

    public OrderController(OrderService orders, CartService carts, CurrentUser currentUser) {
        this.orders = orders;
        this.carts = carts;
        this.currentUser = currentUser;
    }

    /** Replaces POST /order: turns the session cart into an order and empties the cart. */
    @PostMapping
    public ResponseEntity<OrderResponse> place(@Valid @RequestBody CheckoutRequest req,
                                               Authentication auth, HttpSession session) {
        User user = currentUser.require(auth);
        Order order = orders.place(user, req, carts.cart(session));
        return ResponseEntity.created(URI.create("/api/orders/" + order.getId()))
                .body(OrderResponse.from(order));
    }

    /** Replaces /my-orders (newest first). */
    @GetMapping
    public List<OrderResponse> mine(Authentication auth) {
        return orders.forUser(currentUser.require(auth)).stream().map(OrderResponse::from).toList();
    }

    /** Replaces /order-success/:id */
    @GetMapping("/{id}")
    public OrderResponse one(@PathVariable String id, Authentication auth) {
        return OrderResponse.from(orders.getOwned(currentUser.require(auth), id));
    }
}
