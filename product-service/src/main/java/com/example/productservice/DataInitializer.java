package com.example.productservice.config;

import com.example.productservice.model.Product;
import com.example.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.Arrays;

@Configuration
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;

    public DataInitializer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (productRepository.count() == 0) {
            Product p1 = new Product(null, "Classic White T-Shirt", "100% cotton premium t-shirt", new BigDecimal("19.99"), 100, "Shirts", "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=500&q=80");
            Product p2 = new Product(null, "Vintage Denim Jacket", "Classic blue denim jacket with vintage wash", new BigDecimal("89.99"), 50, "Outerwear", "https://images.unsplash.com/photo-1576871337632-b9aef4c17ab9?w=500&q=80");
            Product p3 = new Product(null, "Slim Fit Chinos", "Comfortable stretch cotton chinos in khaki", new BigDecimal("49.99"), 75, "Pants", "https://images.unsplash.com/photo-1473966968600-fa801b869a1a?w=500&q=80");
            Product p4 = new Product(null, "Wool Blend Beanie", "Warm and cozy ribbed knit beanie", new BigDecimal("14.99"), 200, "Accessories", "https://images.unsplash.com/photo-1576871337622-98d48d1cf531?w=500&q=80");
            
            productRepository.saveAll(Arrays.asList(p1, p2, p3, p4));
        }
    }
}
