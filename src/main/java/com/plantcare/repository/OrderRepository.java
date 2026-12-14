package com.plantcare.repository;

import com.plantcare.model.Order;
import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface OrderRepository extends MongoRepository<Order, String> {
    List<Order> findByUserIdOrderByCreatedAtDesc(ObjectId userId);
    Optional<Order> findByIdAndUserId(String id, ObjectId userId);
}
