package com.nebenprojekt.backend.bestellung;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OrderSummaryResponse(
        Long id,
        String orderNumber,
        LocalDate orderDate,
        Long customerId,
        String customerName,
        BigDecimal totalAmount,
        OrderStatus status) {

    public static OrderSummaryResponse from(SalesOrder o) {
        return new OrderSummaryResponse(o.getId(), o.getOrderNumber(), o.getOrderDate(),
                o.getCustomer().getId(), o.getCustomer().getName(), o.getTotalAmount(), o.getStatus());
    }
}
