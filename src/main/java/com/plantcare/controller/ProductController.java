package com.plantcare.controller;

import com.plantcare.dto.ProductResponse;
import com.plantcare.service.ProductService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService products;

    public ProductController(ProductService products) {
        this.products = products;
    }

    /** GET /api/products?q=urea  (replaces /shop?q=) */
    @GetMapping
    public List<ProductResponse> list(@RequestParam(required = false) String q) {
        return products.search(q).stream().map(ProductResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable String id) {
        return ProductResponse.from(products.get(id));
    }
}
