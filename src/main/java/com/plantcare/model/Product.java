package com.plantcare.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Collection "products". Price is in whole rupees. */
@Document(collection = "products")
public class Product {
    @Id
    private String id;
    private String name;
    private long price;
    private String info;
    private String image;
    private String icon;

    public Product() {}

    public Product(String name, long price, String info, String image) {
        this.name = name;
        this.price = price;
        this.info = info;
        this.image = image;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public long getPrice() { return price; }
    public String getInfo() { return info; }
    public String getImage() { return image; }
    public String getIcon() { return icon; }
}
