package com.ebookstore.controller;

import com.ebookstore.dto.CreateOrderRequest;
import com.ebookstore.entity.Order;
import com.ebookstore.entity.User;
import com.ebookstore.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*", maxAge = 3600)
public class OrderController {

    @Autowired
    private OrderService orderService;

    /** POST /api/orders  — create order from the authenticated user's cart */
    @PostMapping
    public ResponseEntity<?> createOrder(
            @AuthenticationPrincipal User currentUser,
            @RequestBody CreateOrderRequest req) {
        if (currentUser == null) return ResponseEntity.status(401).body("Not authenticated");

        Order.PaymentMethod paymentMethod = Order.PaymentMethod.valueOf(req.getPaymentMethod());
        int pointsToRedeem = req.getPointsToRedeem() != null ? req.getPointsToRedeem() : 0;

        Order order = orderService.createOrderFromCart(
                currentUser.getId(),
                req.getShippingAddress(),
                req.getBillingAddress(),
                paymentMethod,
                pointsToRedeem
        );
        return ResponseEntity.ok(order);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<Order> getOrderByOrderNumber(@PathVariable String orderNumber) {
        return ResponseEntity.ok(orderService.getOrderByOrderNumber(orderNumber));
    }

    /** GET /api/orders/my-orders  — returns the authenticated user's orders */
    @GetMapping("/my-orders")
    public ResponseEntity<?> getMyOrders(@AuthenticationPrincipal User currentUser) {
        if (currentUser == null) return ResponseEntity.status(401).body("Not authenticated");
        return ResponseEntity.ok(orderService.getOrdersByUserId(currentUser.getId()));
    }

    /** GET /api/orders/my-orders/paginated */
    @GetMapping("/my-orders/paginated")
    public ResponseEntity<?> getMyOrdersPaginated(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (currentUser == null) return ResponseEntity.status(401).body("Not authenticated");
        Pageable pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());
        return ResponseEntity.ok(orderService.getOrdersByUserId(currentUser.getId(), pageable));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        Order order = orderService.updateOrderStatus(id, Order.OrderStatus.valueOf(status));
        return ResponseEntity.ok(order);
    }

    @PutMapping("/{id}/payment")
    public ResponseEntity<Order> updatePaymentStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> paymentData) {

        Order.PaymentStatus paymentStatus = Order.PaymentStatus.valueOf(paymentData.get("paymentStatus"));
        String transactionId = paymentData.get("transactionId");
        return ResponseEntity.ok(orderService.updatePaymentStatus(id, paymentStatus, transactionId));
    }

    /** DELETE /api/orders/{id}/cancel  — cancel within 48 h */
    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        if (currentUser == null) return ResponseEntity.status(401).body("Not authenticated");
        orderService.cancelOrder(id, currentUser.getId());
        return ResponseEntity.ok("Order cancelled successfully");
    }

    /** POST /api/orders/{id}/buy-again  — re-order items from a previous order */
    @PostMapping("/{id}/buy-again")
    public ResponseEntity<Order> buyAgain(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser,
            @RequestBody(required = false) Map<String, String> overrides) {

        Order previous = orderService.getOrderById(id);
        String shippingAddress = overrides != null
                ? overrides.getOrDefault("shippingAddress", previous.getShippingAddress())
                : previous.getShippingAddress();
        String billingAddress = overrides != null
                ? overrides.getOrDefault("billingAddress", previous.getBillingAddress())
                : previous.getBillingAddress();
        Order.PaymentMethod paymentMethod = (overrides != null && overrides.containsKey("paymentMethod"))
                ? Order.PaymentMethod.valueOf(overrides.get("paymentMethod"))
                : previous.getPaymentMethod();

        Order newOrder = orderService.createOrderFromOrder(id, shippingAddress, billingAddress, paymentMethod);
        return ResponseEntity.ok(newOrder);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<Order>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());
        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }
}

// Made with Bob
