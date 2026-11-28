package com.nebenprojekt.backend.rechnung;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    record InvoicePaid(Long invoiceId, BigDecimal paid) {
    }

    @Query("select new com.nebenprojekt.backend.rechnung.PaymentRepository$InvoicePaid(p.invoice.id, sum(p.amount)) "
            + "from Payment p group by p.invoice.id")
    List<InvoicePaid> sumPerInvoice();
}
