package com.nebenprojekt.backend.kunde;

import java.math.BigDecimal;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        String billingAddress,
        BigDecimal revenue,
        int orderCount,
        int invoiceCount) {
}