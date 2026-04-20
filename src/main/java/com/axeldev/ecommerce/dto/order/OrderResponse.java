package com.axeldev.ecommerce.dto.order;

import com.axeldev.ecommerce.model.Order;
import com.axeldev.ecommerce.model.OrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String status,
        BigDecimal totalAmount,
        List<ItemDetail> items,
        LocalDateTime createdAt
) {
    public record ItemDetail(Long productId, String productName, Integer quantity, BigDecimal unitPrice) {}

    public static OrderResponse from(Order order) {
        List<ItemDetail> items = order.getItems().stream()
                .map(i -> new ItemDetail(i.getProduct().getId(), i.getProduct().getName(),
                        i.getQuantity(), i.getUnitPrice()))
                .toList();
        return new OrderResponse(order.getId(), order.getStatus().name(),
                order.getTotalAmount(), items, order.getCreatedAt());
    }
}
