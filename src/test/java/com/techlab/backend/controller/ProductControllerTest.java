package com.techlab.backend.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.techlab.backend.exception.ProductInUseException;
import com.techlab.backend.exception.ProductNotFoundException;
import com.techlab.backend.model.Product;
import com.techlab.backend.service.ProductService;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    private Product buildProduct() {
        Product product = new Product("Café", 5000, 30, "Bebida",
                "Café molido", "https://placehold.co/300x300?text=Cafe");
        product.setId(1L);
        return product;
    }

    @Test
    void createProduct_validRequest_returnsCreatedWithLocation() throws Exception {
        when(productService.saveProduct(any(Product.class))).thenReturn(buildProduct());

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Café",
                                  "price": 5000,
                                  "stock": 30,
                                  "category": "Bebida",
                                  "description": "Café molido",
                                  "imageUrl": "https://placehold.co/300x300?text=Cafe"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/productos/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Café"))
                .andExpect(jsonPath("$.price").value(5000))
                .andExpect(jsonPath("$.stock").value(30))
                .andExpect(jsonPath("$.category").value("Bebida"))
                .andExpect(jsonPath("$.description").value("Café molido"))
                .andExpect(jsonPath("$.imageUrl").value("https://placehold.co/300x300?text=Cafe"));
    }

    @Test
    void createProduct_invalidData_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "price": 5000,
                                  "stock": 30,
                                  "category": "Bebida"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("El nombre no puede estar vacío"))
                .andExpect(jsonPath("$.path").value("/api/productos"));
    }

    @Test
    void getAllProducts_returnsProductList() throws Exception {
        Product second = new Product("Yerba mate 1kg", 3200, 50, "Bebida");
        second.setId(2L);
        when(productService.listAll()).thenReturn(List.of(buildProduct(), second));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Café"))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void getAllProducts_emptyList_returnsEmptyArray() throws Exception {
        when(productService.listAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getProductById_existingId_returnsProduct() throws Exception {
        when(productService.getProductById(1L)).thenReturn(buildProduct());

        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Café"));
    }

    @Test
    void getProductById_missingId_returnsNotFound() throws Exception {
        when(productService.getProductById(99L)).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("99")));
    }

    @Test
    void getProductById_invalidIdType_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/productos/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void updateProduct_validRequest_returnsUpdatedProduct() throws Exception {
        Product updated = new Product("Yerba mate 1kg", 3200, 50, "Almacén");
        updated.setId(1L);
        when(productService.updateProduct(eq(1L), any(Product.class))).thenReturn(updated);

        mockMvc.perform(put("/api/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Yerba mate 1kg",
                                  "price": 3200,
                                  "stock": 50,
                                  "category": "Almacén"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Yerba mate 1kg"))
                .andExpect(jsonPath("$.price").value(3200));
    }

    @Test
    void updateProduct_missingId_returnsNotFound() throws Exception {
        when(productService.updateProduct(eq(99L), any(Product.class)))
                .thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(put("/api/productos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Yerba mate 1kg",
                                  "price": 3200,
                                  "stock": 50,
                                  "category": "Almacén"
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateProduct_invalidData_returnsBadRequest() throws Exception {
        mockMvc.perform(put("/api/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Café",
                                  "price": -10,
                                  "stock": 30,
                                  "category": "Bebida"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El valor debe ser positivo"));
    }

    @Test
    void deleteProduct_existingId_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isNoContent());

        verify(productService).deleteProduct(1L);
    }

    @Test
    void deleteProduct_missingId_returnsNotFound() throws Exception {
        doThrow(new ProductNotFoundException(99L)).when(productService).deleteProduct(99L);

        mockMvc.perform(delete("/api/productos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("99")));
    }

    @Test
    void deleteProduct_withAssociatedOrders_returnsConflict() throws Exception {
        doThrow(new ProductInUseException(1L)).when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(containsString("pedidos asociados")));
    }
}
