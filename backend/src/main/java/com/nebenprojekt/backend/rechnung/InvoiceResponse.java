package com.nebenprojekt.backend.rechnung;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceResponse(
        Long id,
        String invoiceNumber,
        LocalDate invoiceDate,
        LocalDate dueDate,
        String orderNumber,
        Long customerId,
        String customerName,
        BigDecimal amount,
        BigDecimal paidAmount,
        BigDecimal openAmount,
        InvoiceStatus status) {
}
