package com.plantcare.service;

import com.plantcare.dto.ProductResponse;
import com.plantcare.dto.ScanResponse;
import com.plantcare.exception.ApiException;
import com.plantcare.model.Product;
import com.plantcare.repository.ProductRepository;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ScanService {
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    /** Same sample the old scan.js showed when no AI service was connected. */
    private static final ScanResult DEMO = new ScanResult("Tomato plant", "Solanum lycopersicum",
            "Yellow older leaves (possible nitrogen deficiency)", "Urea (Nitrogen)");

    private final ProductRepository products;
    private final ClaudeVisionClient vision;

    public ScanService(ProductRepository products, ClaudeVisionClient vision) {
        this.products = products;
        this.vision = vision;
    }

    public ScanResponse scan(MultipartFile photo) {
        if (photo == null || photo.isEmpty()) throw ApiException.badRequest("Please choose a photo");
        String type = photo.getContentType();
        if (type == null || !ALLOWED_TYPES.contains(type.toLowerCase())) {
            throw ApiException.badRequest("Upload a JPG, PNG, WEBP or GIF image");
        }

        List<Product> catalogue = products.findAll();
        ScanResult result;
        boolean demo;
        if (vision.isConfigured()) {
            byte[] bytes;
            try {
                bytes = photo.getBytes();
            } catch (IOException e) {
                throw ApiException.badRequest("Could not read the uploaded photo");
            }
            result = vision.analyze(bytes, type.toLowerCase(),
                    catalogue.stream().map(Product::getName).toList());
            demo = false;
        } else {
            result = DEMO;
            demo = true;
        }

        Product match = match(catalogue, result.fertilizer());
        String fertilizer = match != null ? match.getName() : result.fertilizer();
        return new ScanResponse(result.plant(), result.scientificName(), result.health(), fertilizer,
                match == null ? null : ProductResponse.from(match), demo);
    }

    /** The model must pick a name from our catalogue; anything else is treated as "no match". */
    private static Product match(List<Product> catalogue, String wanted) {
        if (wanted == null || wanted.isBlank()) return null;
        for (Product p : catalogue) {
            if (p.getName().equalsIgnoreCase(wanted.trim())) return p;
        }
        String w = wanted.trim().toLowerCase();
        for (Product p : catalogue) {
            String n = p.getName().toLowerCase();
            if (n.contains(w) || w.contains(n)) return p;
        }
        return null;
    }
}
