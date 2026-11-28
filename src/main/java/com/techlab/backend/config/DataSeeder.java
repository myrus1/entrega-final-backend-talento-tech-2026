package com.techlab.backend.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.techlab.backend.model.Product;
import com.techlab.backend.repository.ProductRepository;
import com.techlab.backend.service.ProductService;

/**
 * Carga los productos de ejemplo que antes se agregaban en App.testData().
 * Se desactiva en el perfil "test" para no ensuciar las pruebas.
 */
@Component
@Profile("!test")
public class DataSeeder implements ApplicationRunner {

    private final ProductService productService;
    private final ProductRepository productRepository;

    public DataSeeder(ProductService productService, ProductRepository productRepository) {
        this.productService = productService;
        this.productRepository = productRepository;
    }

    @Override
    public void run(ApplicationArguments args) {

        // Solo carga los datos si la base está vacía
        if (productRepository.count() > 0) {
            return;
        }

        productService.saveProduct(new Product("Café", 5000, 30, "Bebida",
                "Café molido de tueste medio, paquete de 500 g.",
                "https://placehold.co/300x300?text=Cafe"));
        productService.saveProduct(new Product("Yerba mate 1kg", 3200, 50, "Bebida",
                "Yerba mate elaborada con estacionamiento natural.",
                "https://placehold.co/300x300?text=Yerba+Mate"));
        productService.saveProduct(new Product("Galletitas de agua", 1200, 80, "Almacén",
                "Galletitas crocantes sin azúcar agregada.",
                "https://placehold.co/300x300?text=Galletitas"));
        productService.saveProduct(new Product("Fideosar Fainá 500g", 1450, 60, "Almacén",
                "Fideos de sémola de trigo candeal.",
                "https://placehold.co/300x300?text=Fideos"));
        productService.saveProduct(new Product("Detergente líquido 750ml", 2100, 40, "Limpieza",
                "Detergente concentrado con aroma a limón.",
                "https://placehold.co/300x300?text=Detergente"));
        productService.saveProduct(new Product("Queso crema 300g", 3800, 25, "Lácteos",
                "Queso crema untable clásico.",
                "https://placehold.co/300x300?text=Queso+Crema"));
        productService.saveProduct(new Product("Leche descremada 1L", 1500, 50, "Lácteos",
                "Leche parcialmente descremada, sachet de 1 litro.",
                "https://placehold.co/300x300?text=Leche"));
        productService.saveProduct(new Product("Chocolate con almendras", 2900, 35, "Golosinas",
                "Chocolate con leche y almendras enteras.",
                "https://placehold.co/300x300?text=Chocolate"));
    }
}
