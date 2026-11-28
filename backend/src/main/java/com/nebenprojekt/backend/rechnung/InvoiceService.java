package com.nebenprojekt.backend.rechnung;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final Clock clock;

    public InvoiceService(InvoiceRepository invoiceRepository, PaymentRepository paymentRepository, Clock clock) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.clock = clock;
    }

    public List<InvoiceResponse> findAll() {
        return toResponses(invoiceRepository.findAllWithCustomer());
    }

    public List<InvoiceResponse> findByCustomer(Long customerId) {
        return toResponses(invoiceRepository.findByCustomerWithCustomer(customerId));
    }

    private List<InvoiceResponse> toResponses(List<Invoice> invoices) {
        Map<Long, BigDecimal> paid = paymentRepository.sumPerInvoice().stream()
                .collect(Collectors.toMap(PaymentRepository.InvoicePaid::invoiceId,
                        PaymentRepository.InvoicePaid::paid));
        LocalDate today = LocalDate.now(clock);
        return invoices.stream()
                .map(i -> toResponse(i, paid.getOrDefault(i.getId(), BigDecimal.ZERO), today))
                .toList();
    }

    private static InvoiceResponse toResponse(Invoice i, BigDecimal paid, LocalDate today) {
        BigDecimal open = i.getAmount().subtract(paid).max(BigDecimal.ZERO);
        var order = i.getSalesOrder();
        return new InvoiceResponse(i.getId(), i.getInvoiceNumber(), i.getInvoiceDate(), i.getDueDate(),
                order.getOrderNumber(), order.getCustomer().getId(), order.getCustomer().getName(),
                i.getAmount(), paid, open, InvoiceStatus.compute(i.getAmount(), paid, i.getDueDate(), today));
    }
}
