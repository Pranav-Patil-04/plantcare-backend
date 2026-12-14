package com.plantcare.config;

import com.plantcare.model.Product;
import com.plantcare.repository.ProductRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Port of seed.js. Only inserts when the products collection is empty, so it never wipes data. */
@Component
public class DataSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final ProductRepository products;
    private final boolean enabled;

    public DataSeeder(ProductRepository products, @Value("${plantcare.seed.enabled:true}") boolean enabled) {
        this.products = products;
        this.enabled = enabled;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled || products.count() > 0) return;
        products.saveAll(List.of(
                p("Urea (Nitrogen)", "urea", "For yellow older leaves and slow leafy growth.", 199),
                p("NPK 19-19-19", "npk", "Balanced feed for weak, pale plants of all types.", 349),
                p("Bloom Booster (NPK 10-52-10)", "bloom-booster", "High phosphorus feed to help plants flower.", 379),
                p("Bone Meal", "bone-meal", "Phosphorus and calcium for strong roots and blooms.", 299),
                p("Potash (MOP)", "potash", "For brown leaf edges and better fruit quality.", 279),
                p("Vermicompost", "vermicompost", "Organic compost that improves soil and overall health.", 249),
                p("Cow Dung Manure", "cow-dung", "Traditional organic manure for all garden plants.", 149),
                p("Neem Cake", "neem-cake", "Organic soil feed that also helps keep root pests away.", 229),
                p("Mustard Cake", "mustard-cake", "Organic nitrogen source for yellowing and weak growth.", 219),
                p("Seaweed Extract", "seaweed", "Liquid booster for tired or stressed plants.", 399),
                p("Epsom Salt", "epsom-salt", "Magnesium for leaves yellow between the veins.", 189),
                p("Gypsum", "gypsum", "Calcium for dark spots at the bottom of fruits like tomato.", 169),
                p("Humic Acid", "humic-acid", "Improves root growth and nutrient uptake.", 359),
                p("Iron Chelate", "iron-chelate", "For new leaves turning yellow while veins stay green.", 329),
                p("Micronutrient Mix", "micronutrient", "Zinc, iron, boron and more for general deficiency.", 319)));
        log.info("Seeded {} products", products.count());
    }

    private static Product p(String name, String file, String info, long price) {
        return new Product(name, price, info, "/image/products/" + file + ".png");
    }
}
