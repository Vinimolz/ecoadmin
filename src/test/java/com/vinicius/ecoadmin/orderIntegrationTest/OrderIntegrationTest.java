package com.vinicius.ecoadmin.orderIntegrationTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
//import org.springframework.data.mapping.AccessOptions.SetOptions.Propagation;

import com.vinicius.ecoadmin.dto.CreateOrderDTO;
import com.vinicius.ecoadmin.dto.CreateOrderItemDTO;
import com.vinicius.ecoadmin.exceptions.InsufficientStockException;
import com.vinicius.ecoadmin.models.Product;
import com.vinicius.ecoadmin.models.User;
import com.vinicius.ecoadmin.repository.OrderRepository;
import com.vinicius.ecoadmin.repository.ProductRepository;
import com.vinicius.ecoadmin.repository.UserRepository;
import com.vinicius.ecoadmin.service.OrderService;

//import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
public class OrderIntegrationTest {
    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @AfterEach
    void tearDown() {
        orderRepository.deleteAll();
        productRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createOrder_ShouldRollbackEverything_WhenOneProductOutOfStock() {
        // ARRANGE
        Product product1 = productRepository.save(
                new Product("Keyboard", BigDecimal.valueOf(150), 10));
        Product product2 = productRepository.save(
                new Product("Mouse", BigDecimal.valueOf(50), 1)); // only 1 in stock
        User user = userRepository.save(
                new User("Vinicius", "vinicius@email.com"));

        // requesting 5 mice but only 1 available
        CreateOrderItemDTO item1 = new CreateOrderItemDTO(product1.getId(), 2);
        CreateOrderItemDTO item2 = new CreateOrderItemDTO(product2.getId(), 5);
        CreateOrderDTO orderDto = new CreateOrderDTO(
                user.getId(), List.of(item1, item2));

        // ACT + ASSERT — exception is thrown
        assertThrows(InsufficientStockException.class,
                () -> orderService.createOrder(orderDto));

        // ASSERT internals — prove the rollback worked
        Product unchanged1 = productRepository.findById(product1.getId()).get();
        Product unchanged2 = productRepository.findById(product2.getId()).get();

        assertEquals(10, unchanged1.getQuantityInStock()); // keyboard stock untouched
        assertEquals(1, unchanged2.getQuantityInStock()); // mouse stock untouched
        assertEquals(0, orderRepository.count()); // no order persisted
    }

    @Test
    // @Transactional(propagation = Propagation.NOT_SUPPORTED) // ← important,
    // explained below
    void createOrder_ShouldPreventOverselling_UnderConcurrentPurchase()
            throws InterruptedException {

        // ARRANGE — save data outside threads first
        Product product = productRepository.save(
                new Product("Limited Item", BigDecimal.valueOf(500), 1));
        User user1 = userRepository.save(new User("User1", "u1@email.com"));
        User user2 = userRepository.save(new User("User2", "u2@email.com"));

        Long productId = product.getId();
        Long user1Id = user1.getId();
        Long user2Id = user2.getId();

        CreateOrderDTO order1 = new CreateOrderDTO(user1Id,
                List.of(new CreateOrderItemDTO(productId, 1)));
        CreateOrderDTO order2 = new CreateOrderDTO(user2Id,
                List.of(new CreateOrderItemDTO(productId, 1)));

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(2);

        // ACT — fire both orders simultaneously
        Thread t1 = new Thread(() -> {
            try {
                orderService.createOrder(order1);
                successCount.incrementAndGet();
            } catch (Exception e) {
                failCount.incrementAndGet();
            } finally {
                latch.countDown();
            }
        });

        Thread t2 = new Thread(() -> {
            try {
                orderService.createOrder(order2);
                successCount.incrementAndGet();
            } catch (Exception e) {
                failCount.incrementAndGet();
            } finally {
                latch.countDown();
            }
        });

        t1.start();
        t2.start();
        latch.await(); // wait for both threads to complete

        // ASSERT — exactly one succeeded
        assertEquals(1, successCount.get());
        assertEquals(1, failCount.get());

        // Most important assertion — stock never went negative
        Product updated = productRepository.findById(productId).get();
        assertEquals(0, updated.getQuantityInStock());
        assertTrue(updated.getQuantityInStock() >= 0); // never oversold
    }
}
