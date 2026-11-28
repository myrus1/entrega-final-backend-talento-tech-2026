package com.techlab.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.techlab.backend.exception.ProductInUseException;
import com.techlab.backend.exception.ProductNotFoundException;
import com.techlab.backend.model.Product;
import com.techlab.backend.repository.OrderItemRepository;
import com.techlab.backend.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @InjectMocks
    private ProductService productService;

    private Product buildProduct() {
        return new Product("Café", 5000, 30, "Bebida");
    }

    @Test
    void saveProduct_validProduct_savesAndReturnsProductWithId() {
        // El repositorio simula la generación del id por parte de la base de datos
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product product = invocation.getArgument(0);
            product.setId(1L);
            return product;
        });

        Product saved = productService.saveProduct(buildProduct());

        assertThat(saved.getId()).isEqualTo(1L);
        assertThat(saved.getName()).isEqualTo("Café");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void saveProduct_blankName_throwsIllegalArgumentException() {
        Product product = new Product("   ", 5000, 30, "Bebida");

        assertThatThrownBy(() -> productService.saveProduct(product))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El nombre no puede estar vacío");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void saveProduct_nullName_throwsIllegalArgumentException() {
        Product product = new Product(null, 5000, 30, "Bebida");

        assertThatThrownBy(() -> productService.saveProduct(product))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El nombre no puede estar vacío");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void saveProduct_negativePrice_throwsIllegalArgumentException() {
        Product product = new Product("Café", -1, 30, "Bebida");

        assertThatThrownBy(() -> productService.saveProduct(product))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El valor debe ser positivo");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void saveProduct_negativeStock_throwsIllegalArgumentException() {
        Product product = new Product("Café", 5000, -5, "Bebida");

        assertThatThrownBy(() -> productService.saveProduct(product))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El valor debe ser positivo");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void saveProduct_blankCategory_throwsIllegalArgumentException() {
        Product product = new Product("Café", 5000, 30, "  ");

        assertThatThrownBy(() -> productService.saveProduct(product))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("La categoría no puede estar vacía");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void listAll_returnsAllProductsFromRepository() {
        Product first = buildProduct();
        first.setId(1L);
        Product second = new Product("Yerba mate 1kg", 3200, 50, "Bebida");
        second.setId(2L);

        when(productRepository.findAll()).thenReturn(List.of(first, second));

        List<Product> products = productService.listAll();

        assertThat(products).hasSize(2).containsExactly(first, second);
    }

    @Test
    void listAll_emptyRepository_returnsEmptyList() {
        when(productRepository.findAll()).thenReturn(List.of());

        assertThat(productService.listAll()).isEmpty();
    }

    @Test
    void getProductById_existingId_returnsProduct() {
        Product product = buildProduct();
        product.setId(1L);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        Product found = productService.getProductById(1L);

        assertThat(found).isSameAs(product);
    }

    @Test
    void getProductById_missingId_throwsProductNotFoundException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateProduct_existingId_updatesFieldsAndSaves() {
        Product stored = buildProduct();
        stored.setId(1L);
        Product changes = new Product("Yerba mate 1kg", 3200, 50, "Almacén");

        when(productRepository.findById(1L)).thenReturn(Optional.of(stored));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product updated = productService.updateProduct(1L, changes);

        assertThat(updated.getId()).isEqualTo(1L);
        assertThat(updated.getName()).isEqualTo("Yerba mate 1kg");
        assertThat(updated.getPrice()).isEqualTo(3200);
        assertThat(updated.getStock()).isEqualTo(50);
        assertThat(updated.getCategory()).isEqualTo("Almacén");
        verify(productRepository).save(stored);
    }

    @Test
    void updateProduct_missingId_throwsProductNotFoundException() {
        Product changes = new Product("Yerba mate 1kg", 3200, 50, "Almacén");
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateProduct(99L, changes))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateProduct_invalidData_throwsIllegalArgumentException() {
        Product stored = buildProduct();
        stored.setId(1L);
        Product changes = new Product("Café", -10, 30, "Bebida");

        when(productRepository.findById(1L)).thenReturn(Optional.of(stored));

        assertThatThrownBy(() -> productService.updateProduct(1L, changes))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El valor debe ser positivo");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void deleteProduct_existingId_deletesProduct() {
        Product stored = buildProduct();
        stored.setId(1L);
        when(productRepository.findById(1L)).thenReturn(Optional.of(stored));

        productService.deleteProduct(1L);

        verify(productRepository).delete(stored);
    }

    @Test
    void deleteProduct_missingId_throwsProductNotFoundException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.deleteProduct(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");

        verify(productRepository, never()).delete(any(Product.class));
    }

    @Test
    void deleteProduct_withAssociatedOrders_throwsProductInUseException() {
        Product stored = buildProduct();
        stored.setId(1L);
        when(productRepository.findById(1L)).thenReturn(Optional.of(stored));
        when(orderItemRepository.existsByProductId(1L)).thenReturn(true);

        assertThatThrownBy(() -> productService.deleteProduct(1L))
                .isInstanceOf(ProductInUseException.class)
                .hasMessageContaining("pedidos asociados");

        verify(productRepository, never()).delete(any(Product.class));
    }
}
