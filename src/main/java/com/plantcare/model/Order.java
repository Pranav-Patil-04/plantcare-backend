package com.plantcare.model;

import java.time.Instant;
import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/** Collection "orders" - field names match the old mongoose schema. */
@Document(collection = "orders")
public class Order {
    @Id
    private String id;
    @Field("user")
    private ObjectId userId;
    private List<OrderItem> items;
    private long total;
    private String name;
    private String phone;
    private String address; // legacy field from old orders, kept so they still load
    private Shipping shipping;
    private String paymentMethod;
    private String status = "Placed";
    private Instant createdAt = Instant.now();

    public Order() {}

    public Order(ObjectId userId, List<OrderItem> items, long total, String name,
                 String phone, Shipping shipping, String paymentMethod) {
        this.userId = userId;
        this.items = items;
        this.total = total;
        this.name = name;
        this.phone = phone;
        this.shipping = shipping;
        this.paymentMethod = paymentMethod;
    }

    public String getId() { return id; }
    public ObjectId getUserId() { return userId; }
    public List<OrderItem> getItems() { return items == null ? List.of() : items; }
    public long getTotal() { return total; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public Shipping getShipping() { return shipping; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
