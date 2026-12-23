package com.trading.orderservice.dto;

import com.trading.orderservice.enums.OrderType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderRequest(
        @NotBlank(message = "Stock symbol is required")
        String symbol,

        @NotNull(message = "Order type is required")
        OrderType type,

        @Positive(message = "Quantity must be greater than zero")
        int quantity
){

//) {
//    public OrderRequest withUserId(String userId) {
//        return new OrderRequest(
//                userId,
//                symbol,
//                type,
//                quantity
//
//        );
//    }
}
