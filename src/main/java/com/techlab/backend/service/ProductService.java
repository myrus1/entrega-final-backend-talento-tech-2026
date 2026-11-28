package com.techlab.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.techlab.backend.exception.ProductInUseException;
import com.techlab.backend.exception.ProductNotFoundException;
import com.techlab.backend.model.Product;
import com.techlab.backend.repository.OrderItemRepository;
import com.techlab.backend.repository.ProductRepository;
import com.techlab.backend.util.Validator;

/**
 * Lógica de negocio de los productos.
 * Conserva las operaciones del servicio original, ahora contra la base de datos.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductService(ProductRepository productRepository, OrderItemRepository orderItemRepository) {
        this.productRepository = productRepository;
        this.orderItemRepository = orderItemRepository;
    }

    public Product saveProduct(Product product) {

        // Validaciones de los datos del producto
        Validator.validateName(product.getName());
        Validator.validatePrice(product.getPrice());
        Validator.validateStock(product.getStock());
        Validator.validateCategory(product.getCategory());

        // El id lo asigna la base de datos al guardar
        return productRepository.save(product);
    }

    public List<Product> listAll() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product updateProduct(Long id, Product newProduct) {

        Product oldProduct = getProductById(id);

        // Validaciones de los datos del producto
        Validator.validateName(newProduct.getName());
        Validator.validatePrice(newProduct.getPrice());
        Validator.validateStock(newProduct.getStock());
        Validator.validateCategory(newProduct.getCategory());

        oldProduct.setName(newProduct.getName());
        oldProduct.setPrice(newProduct.getPrice());
        oldProduct.setStock(newProduct.getStock());
        oldProduct.setCategory(newProduct.getCategory());

        return productRepository.save(oldProduct);
    }

    public void deleteProduct(Long id) {

        Product product = getProductById(id);

        // No se puede borrar un producto que ya forma parte de un pedido
        if (orderItemRepository.existsByProductId(id)) {
            throw new ProductInUseException(id);
        }

        productRepository.delete(product);
    }
}
