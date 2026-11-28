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

        productService.saveProduct(new Product("Café", 5000, 30, "Bebida"));
        productService.saveProduct(new Product("Yerba mate 1kg", 3200, 50, "Bebida"));
        productService.saveProduct(new Product("Galletitas de agua", 1200, 80, "Almacén"));
        productService.saveProduct(new Product("Fideosar Fainá 500g", 1450, 60, "Almacén"));
        productService.saveProduct(new Product("Detergente líquido 750ml", 2100, 40, "Limpieza"));
        productService.saveProduct(new Product("Queso crema 300g", 3800, 25, "Lácteos"));
        productService.saveProduct(new Product("Leche descremada 1L", 1500, 50, "Lácteos"));
        productService.saveProduct(new Product("Chocolate con almendras", 2900, 35, "Golosinas"));
    }
}
