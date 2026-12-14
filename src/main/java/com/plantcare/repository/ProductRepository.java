package com.plantcare.repository;

import com.plantcare.model.Product;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductRepository extends MongoRepository<Product, String> {
    /** Spring Data escapes the search text, so regex characters in q are harmless. */
    List<Product> findByNameContainingIgnoreCase(String q);
}
