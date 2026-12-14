package com.plantcare.cart;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Per-session shopping cart (guests can shop; login is only needed at checkout). Thread-safe. */
public class Cart implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int MAX_QTY = 99;

    private final Map<String, CartLine> lines = new LinkedHashMap<>();

    public synchronized void add(String productId, String name, long price, String image, int qty) {
        CartLine line = lines.get(productId);
        if (line == null) {
            lines.put(productId, new CartLine(productId, name, price, image, Math.min(qty, MAX_QTY)));
        } else {
            line.setQty(Math.min(line.getQty() + qty, MAX_QTY));
        }
    }

    public synchronized boolean increment(String productId) {
        CartLine line = lines.get(productId);
        if (line == null) return false;
        line.setQty(Math.min(line.getQty() + 1, MAX_QTY));
        return true;
    }

    /** Decrementing the last unit removes the line, like the old cart page. */
    public synchronized boolean decrement(String productId) {
        CartLine line = lines.get(productId);
        if (line == null) return false;
        if (line.getQty() <= 1) lines.remove(productId);
        else line.setQty(line.getQty() - 1);
        return true;
    }

    public synchronized boolean remove(String productId) {
        return lines.remove(productId) != null;
    }

    public synchronized void clear() { lines.clear(); }

    public synchronized Set<String> productIds() { return Set.copyOf(lines.keySet()); }

    /** Defensive copies so callers can't mutate the cart outside the lock. */
    public synchronized List<CartLine> lines() {
        List<CartLine> copy = new ArrayList<>(lines.size());
        for (CartLine l : lines.values()) copy.add(l.copy());
        return copy;
    }

    /** Re-sync with the catalogue: update price/name, drop products that no longer exist. */
    public synchronized void reprice(Map<String, ProductSnapshot> latest) {
        lines.entrySet().removeIf(e -> !latest.containsKey(e.getKey()));
        for (CartLine l : lines.values()) {
            ProductSnapshot p = latest.get(l.getProductId());
            l.refresh(p.name(), p.price(), p.image());
        }
    }

    public record ProductSnapshot(String name, long price, String image) {}
}
