package com.plantcare.dto;

import com.plantcare.model.Order;
import com.plantcare.model.Shipping;
import java.time.Instant;
import java.util.List;

public record OrderResponse(String id, String orderNumber, String status, Instant createdAt,
                            String name, String phone, Shipping shipping, String paymentMethod,
                            List<Line> items, long total) {

    public record Line(String productId, String name, long price, int qty, long subtotal) {}

    public static OrderResponse from(Order o) {
        String id = o.getId();
        String number = id.length() > 6 ? id.substring(id.length() - 6).toUpperCase() : id.toUpperCase();
        List<Line> lines = o.getItems().stream()
                .map(i -> new Line(i.productId(), i.name(), i.price(), i.qty(), i.subtotal()))
                .toList();
        return new OrderResponse(id, number, o.getStatus(), o.getCreatedAt(), o.getName(), o.getPhone(),
                o.getShipping(), o.getPaymentMethod(), lines, o.getTotal());
    }
}
