package com.techlab.backend.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.techlab.backend.dto.ProductRequest;
import com.techlab.backend.dto.ProductResponse;
import com.techlab.backend.model.Product;
import com.techlab.backend.service.ProductService;

import jakarta.validation.Valid;

/**
 * Endpoints REST del CRUD de productos.
 * Reemplaza el menú de consola del proyecto original.
 */
@RestController
@RequestMapping("/api/productos")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Crear un producto -> 201 Created con la ubicación del recurso
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        Product saved = productService.saveProduct(request.toEntity());

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId())
                .toUri();

        return ResponseEntity.created(location).body(ProductResponse.from(saved));
    }

    // Listar todos los productos
    @GetMapping
    public List<ProductResponse> getAllProducts() {
        return productService.listAll().stream()
                .map(ProductResponse::from)
                .toList();
    }

    // Buscar un producto por id
    @GetMapping("/{id}")
    public ProductResponse getProductById(@PathVariable Long id) {
        return ProductResponse.from(productService.getProductById(id));
    }

    // Actualizar un producto existente
    @PutMapping("/{id}")
    public ProductResponse updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        Product updated = productService.updateProduct(id, request.toEntity());
        return ProductResponse.from(updated);
    }

    // Eliminar un producto existente -> 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
