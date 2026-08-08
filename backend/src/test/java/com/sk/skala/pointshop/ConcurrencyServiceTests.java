package com.sk.skala.pointshop;

import static org.assertj.core.api.Assertions.assertThat;

import com.sk.skala.pointshop.data.dto.CustomerSession;
import com.sk.skala.pointshop.data.dto.OrderRequest;
import com.sk.skala.pointshop.data.table.Customer;
import com.sk.skala.pointshop.data.table.OrderItem;
import com.sk.skala.pointshop.data.table.PurchaseOrder;
import com.sk.skala.pointshop.data.table.Product;
import com.sk.skala.pointshop.repository.CustomerRepository;
import com.sk.skala.pointshop.repository.OrderItemRepository;
import com.sk.skala.pointshop.repository.OrderRepository;
import com.sk.skala.pointshop.repository.ProductRepository;
import com.sk.skala.pointshop.service.CustomerService;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ConcurrencyServiceTests {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void concurrentOrdersForSameCustomerDoNotOverspendPoints() throws Exception {
        String customerId = "concurrent01";
        createCustomer(customerId);
        Product product = productRepository.findAll().stream().findFirst().orElseThrow();
        OrderRequest order = order(product.getId(), 40);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger failureCount = new AtomicInteger();

        Future<?> first = executor.submit(() -> placeOrderAfterStart(customerId, order, ready, start, successCount, failureCount));
        Future<?> second = executor.submit(() -> placeOrderAfterStart(customerId, order, ready, start, successCount, failureCount));

        assertThat(ready.await(3, TimeUnit.SECONDS)).isTrue();
        start.countDown();
        first.get(5, TimeUnit.SECONDS);
        second.get(5, TimeUnit.SECONDS);
        executor.shutdown();

        Customer customer = customerRepository.findById(customerId).orElseThrow();
        PurchaseOrder purchaseOrder = orderRepository.findByCustomer_CustomerIdOrderByOrderedAtDesc(customerId).get(0);
        OrderItem orderItem = orderItemRepository.findByPurchaseOrderAndProduct(purchaseOrder, product).get(0);
        assertThat(successCount.get()).isEqualTo(1);
        assertThat(failureCount.get()).isEqualTo(1);
        assertThat(customer.getCustomerPoint()).isEqualTo(1_000_000.0 - product.getProductPrice() * 40);
        assertThat(purchaseOrder.getStatus()).isEqualTo(PurchaseOrder.STATUS_PAID);
        assertThat(orderItem.getQuantity()).isEqualTo(40);
    }

    private void placeOrderAfterStart(
        String customerId,
        OrderRequest order,
        CountDownLatch ready,
        CountDownLatch start,
        AtomicInteger successCount,
        AtomicInteger failureCount
    ) {
        ready.countDown();
        try {
            start.await();
            customerService.placeOrder(customerId, order);
            successCount.incrementAndGet();
        } catch (Exception ex) {
            failureCount.incrementAndGet();
        }
    }

    private void createCustomer(String customerId) {
        CustomerSession session = new CustomerSession();
        session.setCustomerId(customerId);
        session.setCustomerPassword("pw1234");
        session.setCustomerName(customerId);
        customerService.createCustomer(session);
    }

    private OrderRequest order(Long productId, int quantity) {
        OrderRequest request = new OrderRequest();
        request.setProductId(productId);
        request.setQuantity(quantity);
        return request;
    }
}
