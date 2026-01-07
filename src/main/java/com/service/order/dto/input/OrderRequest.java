package com.service.order.dto.input;

import java.util.List;

public record OrderRequest(
        String customerId,
        String customerEmail,
        List<OrderItemRequest> items,
        String paymentMethod,
        String shippingAddress
) {

    public record OrderItemRequest(
            String productId,
            String productName,
            Integer quantity,
            Double unitPrice
    ) {
        public OrderItemRequest {
            if (quantity == null || quantity <= 0) {
                throw new IllegalArgumentException("Quantidade deve ser maior que zero");
            }
            if (unitPrice == null || unitPrice <= 0) {
                throw new IllegalArgumentException("Preço unitário deve ser maior que zero");
            }
        }
    }

    public OrderRequest {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("customerId é obrigatório");
        }
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new IllegalArgumentException("customerEmail é obrigatório");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("items não pode estar vazio");
        }
        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalArgumentException("paymentMethod é obrigatório");
        }
        if (shippingAddress == null || shippingAddress.isBlank()) {
            throw new IllegalArgumentException("shippingAddress é obrigatório");
        }
    }
}