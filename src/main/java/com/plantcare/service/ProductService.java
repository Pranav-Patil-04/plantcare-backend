package com.plantcare.service;

import com.plantcare.exception.ApiException;
import com.plantcare.model.Product;
import com.plantcare.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    public List<Product> search(String q) {
        if (q == null || q.isBlank()) return products.findAll();
        String term = q.trim();
        if (term.length() > 100) term = term.substring(0, 100);
        return products.findByNameContainingIgnoreCase(term);
    }

    public Product get(String id) {
        return products.findById(id).orElseThrow(() -> ApiException.notFound("Product not found"));
    }
}
