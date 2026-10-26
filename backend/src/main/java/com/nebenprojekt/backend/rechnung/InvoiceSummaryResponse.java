package com.nebenprojekt.backend.rechnung;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record InvoiceSummaryResponse(Long id, String invoiceNumber, LocalDate dueDate, BigDecimal amount,
        String status) {

    public static InvoiceSummaryResponse from(Invoice invoice, List<Payment> payments) {
        return new InvoiceSummaryResponse(
                invoice.getId(),
                invoice.getInvoiceNumber(),
                invoice.getDueDate(),
                invoice.getAmount(),
                InvoiceStatus.compute(invoice, payments));
    }
}