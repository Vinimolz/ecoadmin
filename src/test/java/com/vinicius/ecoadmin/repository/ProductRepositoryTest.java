package com.vinicius.ecoadmin.repository;

import com.vinicius.ecoadmin.models.Product;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class ProductRepositoryTest {
    @Autowired
    private ProductRepository productRepository;

    @Test
    void findLowStockProducts_ShouldReturnProducts_underThreshold() {
        // ARRANGE
        productRepository.save(new Product("Laptop", BigDecimal.valueOf(1000), 5));
        productRepository.save(new Product("Mouse", BigDecimal.valueOf(50), 15));
        productRepository.save(new Product("Keyboard", BigDecimal.valueOf(100), 8));

        // ACT
        List<Product> lowStock = productRepository.findLowStockProducts(10);

        // ASSERT
        assertEquals(2, lowStock.size());
        assertTrue(lowStock.stream().anyMatch(p -> p.getName().equals("Laptop")));
        assertTrue(lowStock.stream().anyMatch(p -> p.getName().equals("Keyboard")));
    }

    @Test
    void findLowStockProducts_ShouldReturnEmptyProducts_underThreshold() {
        // ARRANGE
        productRepository.save(new Product("Laptop", BigDecimal.valueOf(1000), 5));
        productRepository.save(new Product("Mouse", BigDecimal.valueOf(50), 15));
        productRepository.save(new Product("Keyboard", BigDecimal.valueOf(100), 8));

        // ACT
        List<Product> lowStock = productRepository.findLowStockProducts(4);

        // ASSERT
        assertNotNull(lowStock);
        assertEquals(0, lowStock.size());
    }

    @Test
    void findByNameIgnoreCase_ShouldReturnMatchingProducts() {
        // ARRANGE
        productRepository.save(new Product("Laptop", BigDecimal.valueOf(1000), 5));
        productRepository.save(new Product("Mouse", BigDecimal.valueOf(50), 15));
        productRepository.save(new Product("Keyboard", BigDecimal.valueOf(100), 8));
        productRepository.save(new Product("Dell Keyboard", BigDecimal.valueOf(100), 8));
        // ACT
        List<Product> products = productRepository.findByNameContainingIgnoreCase("Keyboard");

        // ASSERT
        assertEquals(2, products.size());
        assertTrue(products.stream().anyMatch(p -> p.getName().equals("Keyboard")));
        assertTrue(products.stream().anyMatch(p -> p.getName().equals("Dell Keyboard")));
        assertTrue(products.stream().allMatch(p -> p.getName().toLowerCase().contains("keyboard")));
    }

    @Test
    void findByIdWithLock_ShouldReturnProduct_WhenExists() {
        Product savedProduct = productRepository.save(new Product("Monitor", BigDecimal.valueOf(300), 20));

        Optional<Product> product = productRepository.findByIdWithLock(savedProduct.getId());

        assertTrue(product.isPresent());
        assertEquals("Monitor", product.get().getName());
    }
}
