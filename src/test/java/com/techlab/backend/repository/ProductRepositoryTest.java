package com.techlab.backend.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.techlab.backend.model.Product;

@DataJpaTest
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    void save_newProduct_assignsGeneratedId() {
        Product saved = productRepository.save(new Product("Café", 5000, 30, "Bebida"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Café");
    }

    @Test
    void findAll_withSavedProducts_returnsAllProducts() {
        productRepository.save(new Product("Café", 5000, 30, "Bebida"));
        productRepository.save(new Product("Yerba mate 1kg", 3200, 50, "Bebida"));

        List<Product> products = productRepository.findAll();

        assertThat(products).hasSize(2);
    }

    @Test
    void findById_existingId_returnsProduct() {
        Product saved = productRepository.save(new Product("Café", 5000, 30, "Bebida"));

        assertThat(productRepository.findById(saved.getId())).isPresent();
    }

    @Test
    void deleteById_existingId_removesProduct() {
        Product saved = productRepository.save(new Product("Café", 5000, 30, "Bebida"));

        productRepository.deleteById(saved.getId());

        assertThat(productRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    void save_productWithDescriptionAndImage_persistsBothFields() {
        Product saved = productRepository.save(new Product("Café", 5000, 30, "Bebida",
                "Café molido", "https://placehold.co/300x300?text=Cafe"));

        Product found = productRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getDescription()).isEqualTo("Café molido");
        assertThat(found.getImageUrl()).isEqualTo("https://placehold.co/300x300?text=Cafe");
    }
}
