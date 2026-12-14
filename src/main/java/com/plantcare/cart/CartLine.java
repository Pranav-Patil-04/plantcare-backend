package com.plantcare.cart;

import java.io.Serializable;

public class CartLine implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String productId;
    private String name;
    private long price;
    private String image;
    private int qty;

    public CartLine(String productId, String name, long price, String image, int qty) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.image = image;
        this.qty = qty;
    }

    public CartLine copy() { return new CartLine(productId, name, price, image, qty); }

    public String getProductId() { return productId; }
    public String getName() { return name; }
    public long getPrice() { return price; }
    public String getImage() { return image; }
    public int getQty() { return qty; }

    void setQty(int qty) { this.qty = qty; }
    void refresh(String name, long price, String image) {
        this.name = name;
        this.price = price;
        this.image = image;
    }
}
