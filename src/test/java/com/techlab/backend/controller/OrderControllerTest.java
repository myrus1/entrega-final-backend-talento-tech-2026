package com.techlab.backend.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.techlab.backend.exception.OrderNotFoundException;
import com.techlab.backend.exception.ProductNotFoundException;
import com.techlab.backend.exception.StockInsufficientException;
import com.techlab.backend.model.Order;
import com.techlab.backend.model.OrderItem;
import com.techlab.backend.model.OrderStatus;
import com.techlab.backend.model.Product;
import com.techlab.backend.service.OrderService;

@WebMvcTest(controllers = {OrderController.class, UserOrderController.class})
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    private Order buildOrder() {
        Product product = new Product("Café", 5000, 30, "Bebida");
        product.setId(1L);

        Order order = new Order(5L);
        order.setId(1L);
        order.setCreatedAt(LocalDateTime.of(2026, 11, 28, 12, 0));
        order.addItem(new OrderItem(product, 2, 5000));
        order.setTotal(10000);
        return order;
    }

    @Test
    void createOrder_validRequest_returnsCreatedWithLocation() throws Exception {
        when(orderService.createOrder(any())).thenReturn(buildOrder());

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 5,
                                  "items": [{"productId": 1, "quantity": 2}]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/pedidos/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(5))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.total").value(10000))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].productId").value(1))
                .andExpect(jsonPath("$.items[0].productName").value("Café"))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].subtotal").value(10000));
    }

    @Test
    void createOrder_emptyItems_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 5,
                                  "items": []
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("al menos un producto")))
                .andExpect(jsonPath("$.path").value("/api/pedidos"));
    }

    @Test
    void createOrder_missingUserId_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "items": [{"productId": 1, "quantity": 2}]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("id de usuario")));
    }

    @Test
    void createOrder_insufficientStock_returnsBadRequest() throws Exception {
        when(orderService.createOrder(any()))
                .thenThrow(new StockInsufficientException("Café", 5, 2));

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 5,
                                  "items": [{"productId": 1, "quantity": 5}]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Stock insuficiente")))
                .andExpect(jsonPath("$.message").value(containsString("Café")));
    }

    @Test
    void createOrder_missingProduct_returnsNotFound() throws Exception {
        when(orderService.createOrder(any())).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 5,
                                  "items": [{"productId": 99, "quantity": 1}]
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("99")));
    }

    @Test
    void getAllOrders_returnsOrderList() throws Exception {
        when(orderService.listAll()).thenReturn(List.of(buildOrder()));

        mockMvc.perform(get("/api/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].items.length()").value(1));
    }

    @Test
    void getOrderById_existingId_returnsOrder() throws Exception {
        when(orderService.getOrderById(1L)).thenReturn(buildOrder());

        mockMvc.perform(get("/api/pedidos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void getOrderById_missingId_returnsNotFound() throws Exception {
        when(orderService.getOrderById(99L)).thenThrow(new OrderNotFoundException(99L));

        mockMvc.perform(get("/api/pedidos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("99")));
    }

    @Test
    void updateStatus_validRequest_returnsUpdatedOrder() throws Exception {
        Order shipped = buildOrder();
        shipped.setStatus(OrderStatus.SHIPPED);
        when(orderService.updateStatus(1L, OrderStatus.SHIPPED)).thenReturn(shipped);

        mockMvc.perform(patch("/api/pedidos/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "SHIPPED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHIPPED"));
    }

    @Test
    void updateStatus_invalidStatus_returnsBadRequest() throws Exception {
        mockMvc.perform(patch("/api/pedidos/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "EN_CAMINO"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("cuerpo de la solicitud")));
    }

    @Test
    void getOrdersByUser_returnsUserHistory() throws Exception {
        when(orderService.listByUserId(5L)).thenReturn(List.of(buildOrder()));

        mockMvc.perform(get("/api/usuarios/5/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(5));
    }

    @Test
    void getOrdersByUser_invalidId_returnsBadRequest() throws Exception {
        when(orderService.listByUserId(0L))
                .thenThrow(new IllegalArgumentException("El id de usuario debe ser positivo"));

        mockMvc.perform(get("/api/usuarios/0/pedidos"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El id de usuario debe ser positivo"));
    }
}
