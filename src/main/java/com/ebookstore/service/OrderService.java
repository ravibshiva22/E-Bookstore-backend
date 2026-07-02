package com.ebookstore.service;

import com.ebookstore.entity.*;
import com.ebookstore.repository.OrderRepository;
import com.ebookstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {

    @Autowired private OrderRepository orderRepository;
    @Autowired private UserRepository  userRepository;
    @Autowired private CartService     cartService;
    @Autowired private BookService     bookService;

    // ── Create order from active cart ────────────────────────────────────────

    public Order createOrderFromCart(Long userId, String shippingAddress, String billingAddress,
                                     Order.PaymentMethod paymentMethod) {
        return createOrderFromCart(userId, shippingAddress, billingAddress, paymentMethod, 0);
    }

    public Order createOrderFromCart(Long userId, String shippingAddress, String billingAddress,
                                     Order.PaymentMethod paymentMethod, int pointsToRedeem) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartService.getCartByUserId(userId);
        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setShippingAddress(shippingAddress);
        order.setBillingAddress(billingAddress != null ? billingAddress : shippingAddress);
        order.setPaymentMethod(paymentMethod);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setPaymentStatus(Order.PaymentStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setBook(cartItem.getBook());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(cartItem.getPrice());
            order.addItem(orderItem);
            totalAmount = totalAmount.add(orderItem.getSubtotal());
            bookService.updateStock(cartItem.getBook().getId(), cartItem.getQuantity());
        }

        // Apply gift-points discount (1 pt = $0.01)
        if (pointsToRedeem > 0) {
            BigDecimal discount = BigDecimal.valueOf(pointsToRedeem).multiply(new BigDecimal("0.01"));
            totalAmount = totalAmount.subtract(discount).max(BigDecimal.ZERO);
            // Deduct points from user balance
            int currentPoints = user.getGiftPoints() != null ? user.getGiftPoints() : 0;
            int actualRedeemed = Math.min(pointsToRedeem, currentPoints);
            user.setGiftPoints(currentPoints - actualRedeemed);
            userRepository.save(user);
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        // Award 1 point per dollar spent (rounded down)
        int pointsEarned = totalAmount.intValue();
        int pts = user.getGiftPoints() != null ? user.getGiftPoints() : 0;
        user.setGiftPoints(pts + pointsEarned);
        userRepository.save(user);

        cartService.clearCart(userId);
        return savedOrder;
    }

    // ── Re-order (buy-again) ─────────────────────────────────────────────────

    public Order createOrderFromOrder(Long orderId, String shippingAddress, String billingAddress,
                                      Order.PaymentMethod paymentMethod) {
        Order previousOrder = getOrderById(orderId);

        Order newOrder = new Order();
        newOrder.setUser(previousOrder.getUser());
        newOrder.setShippingAddress(shippingAddress);
        newOrder.setBillingAddress(billingAddress != null ? billingAddress : shippingAddress);
        newOrder.setPaymentMethod(paymentMethod);
        newOrder.setStatus(Order.OrderStatus.PENDING);
        newOrder.setPaymentStatus(Order.PaymentStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItem previousItem : previousOrder.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setBook(previousItem.getBook());
            orderItem.setQuantity(previousItem.getQuantity());
            orderItem.setPrice(previousItem.getPrice());
            newOrder.addItem(orderItem);
            totalAmount = totalAmount.add(orderItem.getSubtotal());
            bookService.updateStock(previousItem.getBook().getId(), previousItem.getQuantity());
        }

        newOrder.setTotalAmount(totalAmount);
        return orderRepository.save(newOrder);
    }

    // ── Lookups ───────────────────────────────────────────────────────────────

    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public Order getOrderByOrderNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId);
    }

    public Page<Order> getOrdersByUserId(Long userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable);
    }

    // ── Status updates ────────────────────────────────────────────────────────

    public Order updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Order order = getOrderById(orderId);
        order.setStatus(status);

        switch (status) {
            case SHIPPED    -> order.setShippedDate(LocalDateTime.now());
            case DELIVERED  -> order.setDeliveredDate(LocalDateTime.now());
            case CANCELLED  -> {
                order.setCancelledDate(LocalDateTime.now());
                // Restore stock
                for (OrderItem item : order.getItems()) {
                    Book book = item.getBook();
                    book.setStockQuantity(book.getStockQuantity() + item.getQuantity());
                    if (book.getStatus() == Book.BookStatus.OUT_OF_STOCK) {
                        book.setStatus(Book.BookStatus.AVAILABLE);
                    }
                }
            }
            default -> {}
        }

        return orderRepository.save(order);
    }

    public Order updatePaymentStatus(Long orderId, Order.PaymentStatus paymentStatus, String transactionId) {
        Order order = getOrderById(orderId);
        order.setPaymentStatus(paymentStatus);
        order.setPaymentTransactionId(transactionId);
        if (paymentStatus == Order.PaymentStatus.COMPLETED) {
            order.setStatus(Order.OrderStatus.CONFIRMED);
        }
        return orderRepository.save(order);
    }

    // ── Cancel within 48 h ────────────────────────────────────────────────────

    public void cancelOrder(Long orderId, Long requestingUserId) {
        Order order = getOrderById(orderId);

        // Ownership check (admin can cancel any order)
        User user = userRepository.findById(requestingUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        boolean isAdmin = user.getRole() == User.Role.ADMIN;
        if (!isAdmin && !order.getUser().getId().equals(requestingUserId)) {
            throw new RuntimeException("Not authorised to cancel this order");
        }

        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new RuntimeException("Order is already cancelled");
        }
        if (Duration.between(order.getOrderDate(), LocalDateTime.now()).toHours() > 48) {
            throw new RuntimeException("Order can only be cancelled within 48 hours of placement");
        }

        updateOrderStatus(orderId, Order.OrderStatus.CANCELLED);
    }

    // ── Recommendations ───────────────────────────────────────────────────────

    public List<Book> getRecommendedBooks(Long userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId).stream()
                .flatMap(order -> order.getItems().stream())
                .map(OrderItem::getBook)
                .collect(Collectors.toMap(Book::getId, b -> b, (first, second) -> first, LinkedHashMap::new))
                .values().stream()
                .limit(6)
                .collect(Collectors.toList());
    }

    // ── Admin ─────────────────────────────────────────────────────────────────

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Page<Order> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }
}

// Made with Bob
