package com.sk.skala.pointshop.service;

import com.sk.skala.pointshop.common.PagedList;
import com.sk.skala.pointshop.common.Response;
import com.sk.skala.pointshop.data.dto.CheckoutRequest;
import com.sk.skala.pointshop.data.dto.CustomerDto;
import com.sk.skala.pointshop.data.dto.CustomerSession;
import com.sk.skala.pointshop.data.dto.LoginResultDto;
import com.sk.skala.pointshop.data.dto.OrderItemDto;
import com.sk.skala.pointshop.data.dto.OrderListDto;
import com.sk.skala.pointshop.data.dto.OrderRequest;
import com.sk.skala.pointshop.data.dto.OrderSummaryDto;
import com.sk.skala.pointshop.data.table.Customer;
import com.sk.skala.pointshop.data.table.OrderItem;
import com.sk.skala.pointshop.data.table.PurchaseOrder;
import com.sk.skala.pointshop.data.table.Product;
import com.sk.skala.pointshop.exception.ErrorCode;
import com.sk.skala.pointshop.exception.ParameterException;
import com.sk.skala.pointshop.exception.ResponseException;
import com.sk.skala.pointshop.repository.CustomerRepository;
import com.sk.skala.pointshop.repository.OrderItemRepository;
import com.sk.skala.pointshop.repository.OrderRepository;
import com.sk.skala.pointshop.repository.ProductRepository;
import com.sk.skala.pointshop.tools.StringUtil;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;
    private final double initialPoint;

    public CustomerService(
        CustomerRepository customerRepository,
        ProductRepository productRepository,
        OrderItemRepository orderItemRepository,
        OrderRepository orderRepository,
        PasswordEncoder passwordEncoder,
        @Value("${app.customer.initial-point}") double initialPoint
    ) {
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.passwordEncoder = passwordEncoder;
        this.initialPoint = initialPoint;
    }

    @Transactional(readOnly = true)
    public Response<PagedList<CustomerDto>> getAllCustomers(int offset, int count) {
        if (offset < 0) {
            throw new ParameterException("offset must be zero or greater");
        }
        if (count <= 0) {
            throw new ParameterException("count must be greater than zero");
        }

        Page<CustomerDto> page = customerRepository.findAll(PageRequest.of(offset, count))
            .map(this::toCustomerDto);
        return Response.ok(new PagedList<>(
            page.getContent(),
            offset,
            page.getNumberOfElements(),
            page.getTotalElements(),
            page.getTotalPages()
        ));
    }

    @Transactional
    public Response<LoginResultDto> createCustomer(CustomerSession session) {
        validateSession(session);
        if (customerRepository.existsById(session.getCustomerId())) {
            throw new ResponseException(ErrorCode.DATA_DUPLICATED, "Customer ID already exists");
        }

        String customerName = StringUtil.isBlank(session.getCustomerName())
            ? session.getCustomerId()
            : session.getCustomerName();
        Customer customer = new Customer(
            session.getCustomerId(),
            customerName,
            passwordEncoder.encode(session.getCustomerPassword()),
            initialPoint
        );
        customer.setProfileImageUrl(randomBasicProfileImageUrl());
        return Response.ok(toLoginResult(customerRepository.save(customer)));
    }

    @Transactional(readOnly = true)
    public Response<LoginResultDto> loginCustomer(CustomerSession session) {
        validateSession(session);
        Customer customer = findCustomer(session.getCustomerId());
        if (!passwordEncoder.matches(session.getCustomerPassword(), customer.getCustomerPassword())) {
            throw new ResponseException(ErrorCode.NOT_AUTHENTICATED, "Invalid customer ID or password");
        }
        return Response.ok(toLoginResult(customer));
    }

    @Transactional(readOnly = true)
    public Response<OrderListDto> getCustomerById(String customerId) {
        Customer customer = findCustomer(customerId);
        List<PurchaseOrder> orders = orderRepository.findByCustomer_CustomerIdOrderByOrderedAtDesc(customerId);
        List<OrderItemDto> products = toAggregatedProductDtos(orders);
        return Response.ok(new OrderListDto(
            customer.getCustomerId(),
            customer.getCustomerName(),
            customer.getCustomerPoint(),
            customer.getProfileImageUrl(),
            products,
            orders.stream().map(this::toOrderSummaryDto).toList()
        ));
    }

    @Transactional(readOnly = true)
    public Response<CustomerDto> getCustomerByName(String customerName) {
        if (StringUtil.isBlank(customerName)) {
            throw new ParameterException("customerName is required");
        }
        Customer customer = customerRepository.findByCustomerName(customerName)
            .orElseThrow(() -> new ResponseException(ErrorCode.DATA_NOT_FOUND, "Customer not found"));
        return Response.ok(toCustomerDto(customer));
    }

    @Transactional
    public Response<CustomerDto> updateCustomer(CustomerDto request) {
        if (request == null || StringUtil.isBlank(request.customerId())) {
            throw new ParameterException("customerId is required");
        }
        Customer customer = findCustomer(request.customerId());
        customer.setCustomerName(StringUtil.isBlank(request.customerName()) ? customer.getCustomerName() : request.customerName());
        customer.setProfileImageUrl(StringUtil.isBlank(request.profileImageUrl()) ? customer.getProfileImageUrl() : request.profileImageUrl());
        if (request.customerPoint() != null && request.customerPoint() < 0) {
            throw new ParameterException("customerPoint must be zero or greater");
        }
        if (request.customerPoint() != null) {
            customer.setCustomerPoint(request.customerPoint());
        }
        return Response.ok(toCustomerDto(customerRepository.save(customer)));
    }

    @Transactional
    public Response<OrderListDto> placeOrder(String customerId, OrderRequest order) {
        validateOrder(order);
        CheckoutRequest checkout = new CheckoutRequest(List.of(order));
        return placeOrder(customerId, checkout);
    }

    @Transactional
    public Response<OrderListDto> placeOrder(String customerId, CheckoutRequest checkout) {
        if (checkout == null || checkout.items() == null || checkout.items().isEmpty()) {
            throw new ParameterException("order items are required");
        }
        checkout.items().forEach(this::validateOrder);

        Customer customer = findCustomerForUpdate(customerId);
        List<OrderLine> lines = checkout.items().stream()
            .map(item -> new OrderLine(findProduct(item.getProductId()), item.getQuantity()))
            .toList();
        double orderAmount = lines.stream()
            .mapToDouble(line -> line.product().getProductPrice() * line.quantity())
            .sum();

        if (customer.getCustomerPoint() < orderAmount) {
            throw new ResponseException(ErrorCode.INSUFFICIENT_FUNDS, "Customer point is insufficient");
        }

        customer.setCustomerPoint(customer.getCustomerPoint() - orderAmount);
        PurchaseOrder purchaseOrder = new PurchaseOrder(customer, orderAmount);
        purchaseOrder.setOrderNumber(createOrderNumber());
        PurchaseOrder savedOrder = orderRepository.save(purchaseOrder);
        lines.forEach(line -> {
            OrderItem savedItem = orderItemRepository.save(new OrderItem(savedOrder, line.product(), line.quantity()));
            savedOrder.getItems().add(savedItem);
        });

        return getCustomerById(customerId);
    }

    @Transactional
    public Response<OrderListDto> cancelOrder(String customerId, OrderRequest order) {
        validateOrder(order);
        Customer customer = findCustomerForUpdate(customerId);
        Product product = findProduct(order.getProductId());
        OrderItem orderItem = orderItemRepository
            .findFirstByPurchaseOrder_CustomerAndProductAndPurchaseOrder_StatusOrderByPurchaseOrder_OrderedAtDesc(
                customer,
                product,
                PurchaseOrder.STATUS_PAID
            )
            .orElseThrow(() -> new ResponseException(ErrorCode.DATA_NOT_FOUND, "Order item not found"));

        if (orderItem.getQuantity() < order.getQuantity()) {
            throw new ResponseException(ErrorCode.INSUFFICIENT_QUANTITY, "Cancel quantity is greater than order quantity");
        }

        PurchaseOrder purchaseOrder = orderItem.getPurchaseOrder();
        double refundAmount = product.getProductPrice() * order.getQuantity();
        int remainingQuantity = orderItem.getQuantity() - order.getQuantity();
        if (remainingQuantity == 0) {
            purchaseOrder.getItems().remove(orderItem);
            orderItemRepository.delete(orderItem);
        } else {
            orderItem.setQuantity(remainingQuantity);
        }
        purchaseOrder.setTotalAmount(purchaseOrder.getTotalAmount() - refundAmount);
        if (purchaseOrder.getItems().isEmpty() || purchaseOrder.getTotalAmount() <= 0) {
            purchaseOrder.setStatus(PurchaseOrder.STATUS_CANCELED);
            purchaseOrder.setTotalAmount(0.0);
        }
        customer.setCustomerPoint(customer.getCustomerPoint() + refundAmount);

        return getCustomerById(customerId);
    }

    @Transactional
    public Response<OrderListDto> cancelPurchaseOrder(String customerId, Long orderId) {
        if (orderId == null || orderId <= 0) {
            throw new ParameterException("orderId must be greater than zero");
        }
        Customer customer = findCustomerForUpdate(customerId);
        PurchaseOrder purchaseOrder = orderRepository.findLockedByIdAndCustomerId(orderId, customerId)
            .orElseThrow(() -> new ResponseException(ErrorCode.DATA_NOT_FOUND, "Order not found"));
        if (!PurchaseOrder.STATUS_PAID.equals(purchaseOrder.getStatus())) {
            throw new ResponseException(ErrorCode.INSUFFICIENT_QUANTITY, "Order is already canceled");
        }
        purchaseOrder.setStatus(PurchaseOrder.STATUS_CANCELED);
        customer.setCustomerPoint(customer.getCustomerPoint() + purchaseOrder.getTotalAmount());

        return getCustomerById(customerId);
    }

    @Transactional
    public Response<Void> deleteCustomer(String customerId) {
        Customer customer = findCustomer(customerId);
        customerRepository.delete(customer);
        return Response.ok();
    }

    public Customer findCustomer(String customerId) {
        if (StringUtil.isBlank(customerId)) {
            throw new ParameterException("customerId is required");
        }
        return customerRepository.findById(customerId)
            .orElseThrow(() -> new ResponseException(ErrorCode.DATA_NOT_FOUND, "Customer not found"));
    }

    private Customer findCustomerForUpdate(String customerId) {
        if (StringUtil.isBlank(customerId)) {
            throw new ParameterException("customerId is required");
        }
        return customerRepository.findLockedByCustomerId(customerId)
            .orElseThrow(() -> new ResponseException(ErrorCode.DATA_NOT_FOUND, "Customer not found"));
    }

    private Product findProduct(Long productId) {
        if (productId == null || productId <= 0) {
            throw new ParameterException("productId must be greater than zero");
        }
        return productRepository.findById(productId)
            .orElseThrow(() -> new ResponseException(ErrorCode.DATA_NOT_FOUND, "Product not found"));
    }

    private void validateOrder(OrderRequest order) {
        if (order == null) {
            throw new ParameterException("order is required");
        }
        if (order.getProductId() == null || order.getProductId() <= 0) {
            throw new ParameterException("productId must be greater than zero");
        }
        if (order.getQuantity() == null || order.getQuantity() <= 0) {
            throw new ParameterException("quantity must be greater than zero");
        }
    }

    private void validateSession(CustomerSession session) {
        if (session == null) {
            throw new ParameterException("customer session is required");
        }
        if (StringUtil.isBlank(session.getCustomerId())) {
            throw new ParameterException("customerId is required");
        }
        if (StringUtil.isBlank(session.getCustomerPassword())) {
            throw new ParameterException("customerPassword is required");
        }
    }

    private CustomerDto toCustomerDto(Customer customer) {
        return new CustomerDto(
            customer.getCustomerId(),
            customer.getCustomerName(),
            customer.getCustomerPoint(),
            customer.getProfileImageUrl()
        );
    }

    private LoginResultDto toLoginResult(Customer customer) {
        return new LoginResultDto(
            customer.getCustomerId(),
            customer.getCustomerName(),
            customer.getCustomerPoint(),
            customer.getProfileImageUrl()
        );
    }

    private OrderItemDto toOrderItemDto(OrderItem orderItem) {
        return new OrderItemDto(
            orderItem.getProduct().getId(),
            orderItem.getProduct().getProductName(),
            orderItem.getProduct().getProductPrice(),
            orderItem.getQuantity(),
            orderItem.getProduct().getProductImageUrl(),
            orderItem.getProduct().getProductCategory()
        );
    }

    private OrderSummaryDto toOrderSummaryDto(PurchaseOrder order) {
        List<OrderItemDto> items = order.getItems().stream()
            .map(this::toOrderItemDto)
            .toList();
        int totalQuantity = items.stream()
            .mapToInt(OrderItemDto::quantity)
            .sum();
        return new OrderSummaryDto(
            order.getId(),
            order.getOrderNumber(),
            order.getOrderedAt(),
            order.getStatus(),
            order.getTotalAmount(),
            totalQuantity,
            items
        );
    }

    private String createOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String randomBasicProfileImageUrl() {
        int index = ThreadLocalRandom.current().nextInt(5);
        return "/images/profile/basic_" + index + ".svg";
    }

    private List<OrderItemDto> toAggregatedProductDtos(List<PurchaseOrder> orders) {
        Map<Long, AggregatedOrderLine> grouped = new LinkedHashMap<>();
        orders.stream()
            .filter(order -> PurchaseOrder.STATUS_PAID.equals(order.getStatus()))
            .map(PurchaseOrder::getItems)
            .flatMap(Collection::stream)
            .forEach(item -> grouped.merge(
                item.getProduct().getId(),
                new AggregatedOrderLine(item.getProduct(), item.getQuantity()),
                (left, right) -> new AggregatedOrderLine(left.product(), left.quantity() + right.quantity())
            ));
        return grouped.values().stream()
            .map(line -> toOrderItemDto(line.product(), line.quantity()))
            .toList();
    }

    private OrderItemDto toOrderItemDto(Product product, Integer quantity) {
        return new OrderItemDto(
            product.getId(),
            product.getProductName(),
            product.getProductPrice(),
            quantity,
            product.getProductImageUrl(),
            product.getProductCategory()
        );
    }

    private record OrderLine(Product product, Integer quantity) {
    }

    private record AggregatedOrderLine(Product product, Integer quantity) {
    }
}
