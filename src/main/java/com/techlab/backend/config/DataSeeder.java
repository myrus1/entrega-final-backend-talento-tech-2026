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

        productService.saveProduct(new Product("Notebook Pro", 120000, 15, "Computación",
                "Notebook de alto rendimiento con 16 GB de RAM, 512 GB SSD y pantalla Full HD.",
                "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=800&q=80"));
        productService.saveProduct(new Product("Smartphone X", 85000, 10, "Celulares",
                "Teléfono inteligente con cámara de 64 MP, pantalla OLED y batería de larga duración.",
                "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=800&q=80"));
        productService.saveProduct(new Product("Auriculares Inalámbricos", 15000, 25, "Audio",
                "Auriculares con cancelación activa de ruido y hasta 24 horas de reproducción.",
                "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80"));
        productService.saveProduct(new Product("Monitor UltraWide", 65000, 5, "Computación",
                "Monitor curvo de 34 pulgadas con resolución WQHD, ideal para productividad y gaming.",
                "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=800&q=80"));
        productService.saveProduct(new Product("Teclado Mecánico", 12000, 20, "Periféricos",
                "Teclado mecánico con switches rojos, retroiluminación RGB y diseño compacto.",
                "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=800&q=80"));
        productService.saveProduct(new Product("Mouse Gamer", 8000, 30, "Periféricos",
                "Mouse ergonómico con sensor óptico de alta precisión y botones programables.",
                "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?auto=format&fit=crop&w=800&q=80"));
        productService.saveProduct(new Product("Smartwatch Fit", 25000, 12, "Wearables",
                "Reloj inteligente con monitor de ritmo cardíaco, GPS y resistencia al agua.",
                "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=800&q=80"));
        productService.saveProduct(new Product("Cámara Web HD", 18000, 3, "Accesorios",
                "Cámara web Full HD 1080p con micrófono integrado y enfoque automático.",
                "https://images.unsplash.com/photo-1587826080692-f439cd0b70da?auto=format&fit=crop&w=800&q=80"));
    }
}
