package com.plantcare.service;

import com.plantcare.cart.Cart;
import com.plantcare.cart.CartLine;
import com.plantcare.dto.CheckoutRequest;
import com.plantcare.exception.ApiException;
import com.plantcare.model.Order;
import com.plantcare.model.OrderItem;
import com.plantcare.model.Product;
import com.plantcare.model.Shipping;
import com.plantcare.model.User;
import com.plantcare.repository.OrderRepository;
import com.plantcare.repository.ProductRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final ProductRepository products;

    public OrderService(OrderRepository orders, ProductRepository products) {
        this.orders = orders;
        this.products = products;
    }

    /** Builds the order from the cart, but prices come from the DB, not from what the browser held. */
    public Order place(User user, CheckoutRequest req, Cart cart) {
        if (!IndianStates.isValid(req.state())) {
            throw ApiException.badRequest("Select a valid state");
        }
        List<CartLine> lines = cart.lines();
        if (lines.isEmpty()) throw ApiException.badRequest("Your cart is empty");

        Map<String, Product> byId = products
                .findAllById(lines.stream().map(CartLine::getProductId).toList())
                .stream().collect(Collectors.toMap(Product::getId, Function.identity()));

        List<OrderItem> items = new ArrayList<>();
        long total = 0;
        for (CartLine line : lines) {
            Product p = byId.get(line.getProductId());
            if (p == null) {
                throw ApiException.conflict(line.getName() + " is no longer available. Please review your cart.");
            }
            items.add(new OrderItem(p.getId(), p.getName(), p.getPrice(), line.getQty()));
            total += p.getPrice() * line.getQty();
        }

        Shipping shipping = new Shipping(req.line1().trim(), blankToNull(req.line2()), blankToNull(req.landmark()),
                req.city().trim(), req.state(), req.pincode());

        Order order = orders.save(new Order(new ObjectId(user.getId()), items, total,
                req.name().trim(), req.phone(), shipping, req.paymentMethodOrDefault()));
        cart.clear();
        return order;
    }

    public List<Order> forUser(User user) {
        return orders.findByUserIdOrderByCreatedAtDesc(new ObjectId(user.getId()));
    }

    /** Someone else's order looks exactly like a missing one. */
    public Order getOwned(User user, String orderId) {
        return orders.findByIdAndUserId(orderId, new ObjectId(user.getId()))
                .orElseThrow(() -> ApiException.notFound("Order not found"));
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
