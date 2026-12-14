package com.plantcare.dto;

import com.plantcare.cart.CartLine;
import java.util.List;

public record CartResponse(List<Line> items, int itemCount, long total) {

    public record Line(String productId, String name, long price, String image, int qty, long subtotal) {}

    public static CartResponse from(List<CartLine> lines) {
        List<Line> items = lines.stream()
                .map(l -> new Line(l.getProductId(), l.getName(), l.getPrice(), l.getImage(),
                        l.getQty(), l.getPrice() * l.getQty()))
                .toList();
        int count = items.stream().mapToInt(Line::qty).sum();
        long total = items.stream().mapToLong(Line::subtotal).sum();
        return new CartResponse(items, count, total);
    }
}
