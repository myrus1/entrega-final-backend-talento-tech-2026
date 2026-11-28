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

import com.techlab.backend.dto.OrderItemRequest;
import com.techlab.backend.dto.OrderRequest;
import com.techlab.backend.exception.OrderNotFoundException;
import com.techlab.backend.exception.ProductNotFoundException;
import com.techlab.backend.exception.StockInsufficientException;
import com.techlab.backend.model.Order;
import com.techlab.backend.model.OrderStatus;
import com.techlab.backend.model.Product;
import com.techlab.backend.repository.OrderRepository;
import com.techlab.backend.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    private Product buildProduct(Long id, String name, double price, int stock) {
        Product product = new Product(name, price, stock, "Almacén");
        product.setId(id);
        return product;
    }

    @Test
    void createOrder_validRequest_discountsStockAndCalculatesTotal() {
        Product coffee = buildProduct(1L, "Café", 1000, 10);
        Product mate = buildProduct(2L, "Yerba mate", 500, 5);

        when(productRepository.findById(1L)).thenReturn(Optional.of(coffee));
        when(productRepository.findById(2L)).thenReturn(Optional.of(mate));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(1L);
            return order;
        });

        OrderRequest request = new OrderRequest(5L, List.of(
                new OrderItemRequest(1L, 2),
                new OrderItemRequest(2L, 3)));

        Order order = orderService.createOrder(request);

        assertThat(order.getId()).isEqualTo(1L);
        assertThat(order.getUserId()).isEqualTo(5L);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.getItems()).hasSize(2);
        assertThat(order.getTotal()).isEqualTo(3500);
        assertThat(coffee.getStock()).isEqualTo(8);
        assertThat(mate.getStock()).isEqualTo(2);
        verify(orderRepository).save(order);
    }

    @Test
    void createOrder_insufficientStock_throwsExceptionAndDoesNotSave() {
        Product coffee = buildProduct(1L, "Café", 1000, 1);
        when(productRepository.findById(1L)).thenReturn(Optional.of(coffee));

        OrderRequest request = new OrderRequest(5L, List.of(new OrderItemRequest(1L, 2)));

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(StockInsufficientException.class)
                .hasMessageContaining("Stock insuficiente")
                .hasMessageContaining("Café")
                .hasMessageContaining("solicitado 2")
                .hasMessageContaining("disponible 1");

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createOrder_missingProduct_throwsProductNotFoundException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        OrderRequest request = new OrderRequest(5L, List.of(new OrderItemRequest(99L, 1)));

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createOrder_emptyItems_throwsIllegalArgumentException() {
        OrderRequest request = new OrderRequest(5L, List.of());

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El pedido debe tener al menos un producto");

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createOrder_nullUserId_throwsIllegalArgumentException() {
        OrderRequest request = new OrderRequest(null, List.of(new OrderItemRequest(1L, 1)));

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El id de usuario es obligatorio y debe ser positivo");
    }

    @Test
    void createOrder_duplicateProducts_throwsIllegalArgumentException() {
        OrderRequest request = new OrderRequest(5L, List.of(
                new OrderItemRequest(1L, 1),
                new OrderItemRequest(1L, 2)));

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El pedido no puede tener productos duplicados");

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createOrder_nonPositiveQuantity_throwsIllegalArgumentException() {
        OrderRequest request = new OrderRequest(5L, List.of(new OrderItemRequest(1L, 0)));

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("La cantidad debe ser mayor a cero");
    }

    @Test
    void listAll_returnsOrdersFromRepository() {
        Order order = new Order(5L);
        when(orderRepository.findAllWithItems()).thenReturn(List.of(order));

        assertThat(orderService.listAll()).containsExactly(order);
    }

    @Test
    void getOrderById_existingId_returnsOrder() {
        Order order = new Order(5L);
        order.setId(1L);
        when(orderRepository.findByIdWithItems(1L)).thenReturn(Optional.of(order));

        assertThat(orderService.getOrderById(1L)).isSameAs(order);
    }

    @Test
    void getOrderById_missingId_throwsOrderNotFoundException() {
        when(orderRepository.findByIdWithItems(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderById(99L))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void listByUserId_returnsUserOrders() {
        Order order = new Order(5L);
        when(orderRepository.findByUserIdWithItems(5L)).thenReturn(List.of(order));

        assertThat(orderService.listByUserId(5L)).containsExactly(order);
    }

    @Test
    void listByUserId_invalidId_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> orderService.listByUserId(0L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El id de usuario debe ser positivo");
    }

    @Test
    void updateStatus_existingOrder_updatesStatus() {
        Order order = new Order(5L);
        order.setId(1L);
        when(orderRepository.findByIdWithItems(1L)).thenReturn(Optional.of(order));

        Order updated = orderService.updateStatus(1L, OrderStatus.SHIPPED);

        assertThat(updated.getStatus()).isEqualTo(OrderStatus.SHIPPED);
    }

    @Test
    void updateStatus_missingOrder_throwsOrderNotFoundException() {
        when(orderRepository.findByIdWithItems(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.updateStatus(99L, OrderStatus.CANCELLED))
                .isInstanceOf(OrderNotFoundException.class);
    }
}
