package com.nebenprojekt.backend.rechnung;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Status einer Rechnung. Wird bei jeder Abfrage aus Betrag, Zahlungen und
 * Fälligkeit berechnet, damit er nie im Widerspruch zu den Daten steht.
 */
public enum InvoiceStatus {
    OPEN, PARTIALLY_PAID, PAID, OVERDUE;

    public static InvoiceStatus compute(BigDecimal amount, BigDecimal paid, LocalDate dueDate, LocalDate today) {
        if (paid.compareTo(amount) >= 0) {
            return PAID;
        }
        if (dueDate.isBefore(today)) {
            return OVERDUE;
        }
        return paid.signum() > 0 ? PARTIALLY_PAID : OPEN;
    }
}
