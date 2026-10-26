package com.nebenprojekt.backend.rechnung;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class InvoiceStatus {

    private InvoiceStatus() {
    }

    public static String compute(Invoice invoice, List<Payment> payments) {
        BigDecimal paid = payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (paid.compareTo(invoice.getAmount()) >= 0) {
            return "PAID";
        }
        if (invoice.getDueDate().isBefore(LocalDate.now())) {
            return "OVERDUE";
        }
        return "OPEN";
    }
}