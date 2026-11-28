package com.nebenprojekt.backend.rechnung;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class InvoiceStatusTest {

    static final BigDecimal AMOUNT = new BigDecimal("100.00");
    static final LocalDate DUE = LocalDate.of(2026, 10, 31);

    static InvoiceStatus status(String paid, LocalDate today) {
        return InvoiceStatus.compute(AMOUNT, new BigDecimal(paid), DUE, today);
    }

    @Test
    void offenOhneZahlungVorFaelligkeit() {
        assertThat(status("0", DUE)).isEqualTo(InvoiceStatus.OPEN);
    }

    @Test
    void teilweiseBezahlt() {
        assertThat(status("40.00", DUE)).isEqualTo(InvoiceStatus.PARTIALLY_PAID);
    }

    @Test
    void bezahltAuchBeiUeberzahlungUndNachFaelligkeit() {
        assertThat(status("100.00", DUE.plusDays(30))).isEqualTo(InvoiceStatus.PAID);
        assertThat(status("120.00", DUE)).isEqualTo(InvoiceStatus.PAID);
    }

    @Test
    void ueberfaelligAbDemTagNachDerFaelligkeit() {
        assertThat(status("0", DUE.plusDays(1))).isEqualTo(InvoiceStatus.OVERDUE);
        assertThat(status("40.00", DUE.plusDays(1))).isEqualTo(InvoiceStatus.OVERDUE);
    }
}
