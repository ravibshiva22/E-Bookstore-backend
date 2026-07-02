package com.ebookstore.controller;

import com.ebookstore.entity.Cart;
import com.ebookstore.entity.CartItem;
import com.ebookstore.entity.User;
import com.ebookstore.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping
    public ResponseEntity<?> getCart(@AuthenticationPrincipal User currentUser) {
        if (currentUser == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        Cart cart = cartService.getCartByUserId(currentUser.getId());
        return ResponseEntity.ok(cart);
    }

    @PostMapping("/items")
    public ResponseEntity<?> addItemToCart(
            @AuthenticationPrincipal User currentUser,
            @RequestParam Long bookId,
            @RequestParam(defaultValue = "1") Integer quantity) {
        if (currentUser == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        CartItem item = cartService.addItemToCart(currentUser.getId(), bookId, quantity);
        return ResponseEntity.ok(item);
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<?> updateCartItem(
            @PathVariable Long itemId,
            @RequestParam Integer quantity) {

        CartItem item = cartService.updateCartItemQuantity(itemId, quantity);
        return ResponseEntity.ok(item);
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<?> removeCartItem(@PathVariable Long itemId) {
        cartService.removeItemFromCart(itemId);
        return ResponseEntity.ok("Item removed from cart");
    }

    @DeleteMapping("/clear")
    public ResponseEntity<?> clearCart(@AuthenticationPrincipal User currentUser) {
        if (currentUser == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        cartService.clearCart(currentUser.getId());
        return ResponseEntity.ok("Cart cleared");
    }

    @GetMapping("/total")
    public ResponseEntity<?> getCartTotal(@AuthenticationPrincipal User currentUser) {
        if (currentUser == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        BigDecimal total = cartService.getCartTotal(currentUser.getId());
        int itemCount = cartService.getCartItemCount(currentUser.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("total", total);
        response.put("itemCount", itemCount);

        return ResponseEntity.ok(response);
    }
}

// Made with Bob
