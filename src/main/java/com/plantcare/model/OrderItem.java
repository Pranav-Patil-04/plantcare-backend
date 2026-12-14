package com.plantcare.model;

/** Embedded in Order. Price is a snapshot taken at order time. */
public record OrderItem(String productId, String name, long price, int qty) {
    public long subtotal() { return price * qty; }
}
