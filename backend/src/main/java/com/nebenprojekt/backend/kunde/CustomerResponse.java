package com.nebenprojekt.backend.kunde;

import java.math.BigDecimal;

/**
 * Kunde mit Kennzahlen. Der Umsatz zählt alle nicht stornierten Aufträge.
 */
public record CustomerResponse(
        Long id,
        String name,
        String email,
        String billingAddress,
        BigDecimal revenue,
        long orderCount,
        long invoiceCount) {
}
