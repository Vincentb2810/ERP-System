package com.nebenprojekt.backend.bestellung;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalesOrderSummaryResponse(Long id, String orderNumber, LocalDate orderDate, BigDecimal totalAmount,
        String status) {

    public static SalesOrderSummaryResponse from(SalesOrder order) {
        String orderNumber = "AU-" + String.format("%04d", order.getId());
        return new SalesOrderSummaryResponse(order.getId(), orderNumber, order.getOrderDate(), order.getTotalAmount(),
                order.getStatus().name());
    }
}