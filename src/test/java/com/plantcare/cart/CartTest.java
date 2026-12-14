package com.plantcare.cart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class CartTest {

    @Test
    void addingSameProductTwiceIncreasesQty() {
        Cart cart = new Cart();
        cart.add("p1", "Urea", 199, "/u.png", 1);
        cart.add("p1", "Urea", 199, "/u.png", 2);
        assertEquals(1, cart.lines().size());
        assertEquals(3, cart.lines().get(0).getQty());
    }

    @Test
    void quantityIsCappedAt99() {
        Cart cart = new Cart();
        cart.add("p1", "Urea", 199, "/u.png", 99);
        cart.increment("p1");
        assertEquals(Cart.MAX_QTY, cart.lines().get(0).getQty());
    }

    @Test
    void decrementingLastUnitRemovesLine() {
        Cart cart = new Cart();
        cart.add("p1", "Urea", 199, "/u.png", 1);
        assertTrue(cart.decrement("p1"));
        assertTrue(cart.lines().isEmpty());
        assertFalse(cart.decrement("p1"));
    }

    @Test
    void repriceUpdatesPricesAndDropsMissingProducts() {
        Cart cart = new Cart();
        cart.add("p1", "Urea", 199, "/u.png", 2);
        cart.add("p2", "Gone", 100, "/g.png", 1);
        cart.reprice(Map.of("p1", new Cart.ProductSnapshot("Urea (Nitrogen)", 250, "/u2.png")));
        assertEquals(1, cart.lines().size());
        assertEquals(250, cart.lines().get(0).getPrice());
        assertEquals("Urea (Nitrogen)", cart.lines().get(0).getName());
    }

    @Test
    void returnedLinesAreCopies() {
        Cart cart = new Cart();
        cart.add("p1", "Urea", 199, "/u.png", 1);
        cart.lines().clear();
        assertEquals(1, cart.lines().size());
    }
}
