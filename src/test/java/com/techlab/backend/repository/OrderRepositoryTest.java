package com.techlab.backend.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.techlab.backend.model.Order;
import com.techlab.backend.model.OrderItem;
import com.techlab.backend.model.Product;

@DataJpaTest
@ActiveProfiles("test")
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    private Order buildOrder(Product product, Long userId) {
        Order order = new Order(userId);
        OrderItem item = new OrderItem(product, 2, product.getPrice());
        order.addItem(item);
        order.setTotal(item.getSubtotal());
        return order;
    }

    @Test
    void save_orderWithItems_persistsOrderAndItems() {
        Product product = productRepository.save(new Product("Café", 1000, 10, "Bebida"));

        Order saved = orderRepository.saveAndFlush(buildOrder(product, 5L));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getItems()).hasSize(1);
        assertThat(saved.getItems().get(0).getId()).isNotNull();
        assertThat(saved.getItems().get(0).getSubtotal()).isEqualTo(2000);
    }

    @Test
    void findByIdWithItems_returnsOrderWithItemsAndProduct() {
        Product product = productRepository.save(new Product("Café", 1000, 10, "Bebida"));
        Order saved = orderRepository.saveAndFlush(buildOrder(product, 5L));

        Order found = orderRepository.findByIdWithItems(saved.getId()).orElseThrow();

        assertThat(found.getItems()).hasSize(1);
        assertThat(found.getItems().get(0).getProduct().getName()).isEqualTo("Café");
    }

    @Test
    void findByUserIdWithItems_returnsOnlyThatUserOrders() {
        Product product = productRepository.save(new Product("Café", 1000, 10, "Bebida"));
        orderRepository.saveAndFlush(buildOrder(product, 5L));
        orderRepository.saveAndFlush(buildOrder(product, 7L));

        List<Order> orders = orderRepository.findByUserIdWithItems(5L);

        assertThat(orders).hasSize(1);
        assertThat(orders.get(0).getUserId()).isEqualTo(5L);
        assertThat(orders.get(0).getItems()).hasSize(1);
    }

    @Test
    void findAllWithItems_returnsAllOrdersWithItems() {
        Product product = productRepository.save(new Product("Café", 1000, 10, "Bebida"));
        orderRepository.saveAndFlush(buildOrder(product, 5L));
        orderRepository.saveAndFlush(buildOrder(product, 7L));

        List<Order> orders = orderRepository.findAllWithItems();

        assertThat(orders).hasSize(2);
        assertThat(orders).allSatisfy(order -> assertThat(order.getItems()).hasSize(1));
    }
}
