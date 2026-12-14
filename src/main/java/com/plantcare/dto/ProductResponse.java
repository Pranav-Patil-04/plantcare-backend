package com.plantcare.dto;

import com.plantcare.model.Product;

public record ProductResponse(String id, String name, long price, String info, String image, String icon) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getPrice(), p.getInfo(), p.getImage(), p.getIcon());
    }
}
