package com.nebenprojekt.backend.dashboard;

import com.nebenprojekt.backend.bestellung.OrderStatus;
import com.nebenprojekt.backend.bestellung.OrderSummaryResponse;
import com.nebenprojekt.backend.rechnung.InvoiceStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Kennzahlen für die Startseite. Jeder Abschnitt ist {@code null}, wenn der
 * angemeldete Benutzer für den Bereich keine Leserechte hat.
 */
public record DashboardResponse(
        OrderKpis orders,
        InvoiceKpis invoices,
        StockKpis stock,
        List<OrderSummaryResponse> recentOrders) {

    public record OrderKpis(long openCount, long shippedCount, Map<OrderStatus, Long> statusCounts,
            List<MonthlyRevenue> revenueByMonth) {
    }

    /** Umsatz eines Monats im Format "2026-10". */
    public record MonthlyRevenue(String month, BigDecimal amount) {
    }

    public record InvoiceKpis(BigDecimal openAmount, long overdueCount, Map<InvoiceStatus, Long> statusCounts) {
    }

    public record StockKpis(long lowStockCount, long outOfStockCount) {
    }
}
