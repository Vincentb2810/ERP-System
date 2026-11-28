package com.nebenprojekt.backend.bestellung;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record OrderDetailResponse(
        Long id,
        String orderNumber,
        LocalDate orderDate,
        Long customerId,
        String customerName,
        String createdBy,
        BigDecimal totalAmount,
        OrderStatus status,
        List<Position> positions) {

    public record Position(String articleNumber, String productName, int quantity, BigDecimal unitPrice,
            BigDecimal lineTotal) {
    }

    public static OrderDetailResponse from(SalesOrder o) {
        List<Position> positions = o.getPositions().stream()
                .map(p -> new Position(p.getProduct().getArticleNumber(), p.getProduct().getName(),
                        p.getQuantity(), p.getUnitPrice(), p.getLineTotal()))
                .toList();
        return new OrderDetailResponse(o.getId(), o.getOrderNumber(), o.getOrderDate(),
                o.getCustomer().getId(), o.getCustomer().getName(), o.getUser().getName(),
                o.getTotalAmount(), o.getStatus(), positions);
    }
}
