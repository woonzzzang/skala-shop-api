package com.sk.skala.pointshop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sk.skala.pointshop.common.Response;
import com.sk.skala.pointshop.data.dto.CustomerSession;
import com.sk.skala.pointshop.data.dto.OrderListDto;
import com.sk.skala.pointshop.data.dto.OrderRequest;
import com.sk.skala.pointshop.data.table.Customer;
import com.sk.skala.pointshop.data.table.OrderItem;
import com.sk.skala.pointshop.data.table.PurchaseOrder;
import com.sk.skala.pointshop.data.table.Product;
import com.sk.skala.pointshop.exception.ErrorCode;
import com.sk.skala.pointshop.exception.ResponseException;
import com.sk.skala.pointshop.repository.CustomerRepository;
import com.sk.skala.pointshop.repository.OrderItemRepository;
import com.sk.skala.pointshop.repository.OrderRepository;
import com.sk.skala.pointshop.repository.ProductRepository;
import com.sk.skala.pointshop.service.CustomerService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class OrderServiceTests {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void placeOrderDeductsPoint() {
        String customerId = createCustomer("order01");
        Product product = firstProduct();

        Response<OrderListDto> response = customerService.placeOrder(customerId, order(product.getId(), 2));

        assertThat(response.body().customerPoint()).isEqualTo(1_000_000.0 - product.getProductPrice() * 2);
        assertThat(response.body().products()).hasSize(1);
        assertThat(response.body().products().get(0).quantity()).isEqualTo(2);
        assertThat(response.body().orders()).hasSize(1);
        assertThat(response.body().orders().get(0).orderNumber()).startsWith("ORD-");
        assertThat(response.body().orders().get(0).status()).isEqualTo(PurchaseOrder.STATUS_PAID);
    }

    @Test
    void placeOrderCreatesSeparateOrdersForSameProduct() {
        String customerId = createCustomer("order02");
        Product product = firstProduct();

        customerService.placeOrder(customerId, order(product.getId(), 2));
        Response<OrderListDto> response = customerService.placeOrder(customerId, order(product.getId(), 3));

        List<OrderItem> stored = orderItemRepository.findByPurchaseOrder_Customer_CustomerId(customerId);
        assertThat(stored).hasSize(2);
        assertThat(response.body().orders()).hasSize(2);
        assertThat(response.body().products()).hasSize(1);
        assertThat(response.body().products().get(0).quantity()).isEqualTo(5);
        assertThat(response.body().customerPoint()).isEqualTo(1_000_000.0 - product.getProductPrice() * 5);
    }

    @Test
    void placeOrderFailsWhenPointIsInsufficient() {
        String customerId = createCustomer("order03");
        Product product = firstProduct();

        assertThatThrownBy(() -> customerService.placeOrder(customerId, order(product.getId(), 100)))
            .isInstanceOf(ResponseException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.INSUFFICIENT_FUNDS);

        assertThat(customer(customerId).getCustomerPoint()).isEqualTo(1_000_000.0);
        assertThat(orderItemRepository.findByPurchaseOrder_Customer_CustomerId(customerId)).isEmpty();
    }

    @Test
    void cancelPurchaseOrderRefundsPointAndMarksOrderCanceled() {
        String customerId = createCustomer("order04");
        Product product = firstProduct();
        Response<OrderListDto> placed = customerService.placeOrder(customerId, order(product.getId(), 2));
        Long orderId = placed.body().orders().get(0).orderId();

        Response<OrderListDto> response = customerService.cancelPurchaseOrder(customerId, orderId);

        PurchaseOrder stored = orderRepository.findById(orderId).orElseThrow();
        assertThat(response.body().customerPoint()).isEqualTo(1_000_000.0);
        assertThat(response.body().products()).isEmpty();
        assertThat(stored.getStatus()).isEqualTo(PurchaseOrder.STATUS_CANCELED);
    }

    @Test
    void cancelOrderByProductCanPartiallyDecreaseQuantityForCompatibility() {
        String customerId = createCustomer("order05");
        Product product = firstProduct();
        Response<OrderListDto> placed = customerService.placeOrder(customerId, order(product.getId(), 2));

        Response<OrderListDto> response = customerService.cancelOrder(customerId, order(product.getId(), 1));

        assertThat(response.body().customerPoint()).isEqualTo(1_000_000.0 - product.getProductPrice());
        assertThat(response.body().products()).hasSize(1);
        assertThat(response.body().products().get(0).quantity()).isEqualTo(1);
        assertThat(orderRepository.findById(placed.body().orders().get(0).orderId()).orElseThrow().getStatus())
            .isEqualTo(PurchaseOrder.STATUS_PAID);
    }

    @Test
    void cancelPurchaseOrderFailsWhenAlreadyCanceled() {
        String customerId = createCustomer("order06");
        Product product = firstProduct();
        Response<OrderListDto> placed = customerService.placeOrder(customerId, order(product.getId(), 2));
        Long orderId = placed.body().orders().get(0).orderId();
        customerService.cancelPurchaseOrder(customerId, orderId);

        assertThatThrownBy(() -> customerService.cancelPurchaseOrder(customerId, orderId))
            .isInstanceOf(ResponseException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.INSUFFICIENT_QUANTITY);

        assertThat(customer(customerId).getCustomerPoint()).isEqualTo(1_000_000.0);
    }

    private String createCustomer(String customerId) {
        CustomerSession session = new CustomerSession();
        session.setCustomerId(customerId);
        session.setCustomerPassword("pw1234");
        session.setCustomerName(customerId);
        customerService.createCustomer(session);
        return customerId;
    }

    private Product firstProduct() {
        return productRepository.findAll().stream().findFirst().orElseThrow();
    }

    private Customer customer(String customerId) {
        return customerRepository.findById(customerId).orElseThrow();
    }

    private OrderRequest order(Long productId, int quantity) {
        OrderRequest request = new OrderRequest();
        request.setProductId(productId);
        request.setQuantity(quantity);
        return request;
    }
}
