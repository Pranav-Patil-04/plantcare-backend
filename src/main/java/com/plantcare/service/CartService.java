package com.plantcare.service;

import com.plantcare.cart.Cart;
import com.plantcare.dto.CartResponse;
import com.plantcare.exception.ApiException;
import com.plantcare.model.Product;
import com.plantcare.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class CartService {
    public static final String SESSION_KEY = "cart";

    private final ProductRepository products;

    public CartService(ProductRepository products) {
        this.products = products;
    }

    /** The raw session cart (created on first use). */
    public Cart cart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute(SESSION_KEY);
        if (cart == null) {
            cart = new Cart();
            session.setAttribute(SESSION_KEY, cart);
        }
        return cart;
    }

    public CartResponse view(HttpSession session) {
        Cart cart = cart(session);
        refresh(cart);
        return CartResponse.from(cart.lines());
    }

    public CartResponse add(HttpSession session, String productId, int qty) {
        Product p = products.findById(productId)
                .orElseThrow(() -> ApiException.notFound("Product not found"));
        cart(session).add(p.getId(), p.getName(), p.getPrice(), p.getImage(), qty);
        return view(session);
    }

    public CartResponse update(HttpSession session, String productId, String action) {
        Cart cart = cart(session);
        boolean found = switch (action) {
            case "inc" -> cart.increment(productId);
            case "dec" -> cart.decrement(productId);
            case "remove" -> cart.remove(productId);
            default -> throw ApiException.badRequest("Unknown action");
        };
        if (!found) throw ApiException.notFound("Item is not in the cart");
        return view(session);
    }

    public CartResponse remove(HttpSession session, String productId) {
        if (!cart(session).remove(productId)) throw ApiException.notFound("Item is not in the cart");
        return view(session);
    }

    public CartResponse clear(HttpSession session) {
        cart(session).clear();
        return view(session);
    }

    /** Prices shown in the cart always come from the database, never from the browser. */
    private void refresh(Cart cart) {
        var ids = cart.productIds();
        if (ids.isEmpty()) return;
        Map<String, Cart.ProductSnapshot> latest = new HashMap<>();
        for (Product p : products.findAllById(ids)) {
            latest.put(p.getId(), new Cart.ProductSnapshot(p.getName(), p.getPrice(), p.getImage()));
        }
        cart.reprice(latest);
    }
}
