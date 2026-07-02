package com.ebookstore.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {
    private String shippingAddress;
    private String billingAddress;
    private String paymentMethod;
    /** Optional: number of gift points to redeem against this order */
    private Integer pointsToRedeem;
}

// Made with Bob
