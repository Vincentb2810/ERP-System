package com.nebenprojekt.backend.kunde;

import com.nebenprojekt.backend.bestellung.SalesOrder;
import com.nebenprojekt.backend.bestellung.SalesOrderRepository;
import com.nebenprojekt.backend.bestellung.SalesOrderSummaryResponse;
import com.nebenprojekt.backend.rechnung.InvoiceRepository;
import com.nebenprojekt.backend.rechnung.InvoiceSummaryResponse;
import com.nebenprojekt.backend.rechnung.PaymentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerRepository customerRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;

    public CustomerController(CustomerRepository customerRepository,
            SalesOrderRepository salesOrderRepository,
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository) {
        this.customerRepository = customerRepository;
        this.salesOrderRepository = salesOrderRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
    }

    @GetMapping
    public List<CustomerResponse> getAll() {
        return customerRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getOne(@PathVariable Long id) {
        return customerRepository.findById(id)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/orders")
    public List<SalesOrderSummaryResponse> getOrders(@PathVariable Long id) {
        return salesOrderRepository.findByCustomerId(id).stream()
                .map(SalesOrderSummaryResponse::from)
                .toList();
    }

    @GetMapping("/{id}/invoices")
    public List<InvoiceSummaryResponse> getInvoices(@PathVariable Long id) {
        return salesOrderRepository.findByCustomerId(id).stream()
                .map(order -> invoiceRepository.findBySalesOrderId(order.getId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(invoice -> InvoiceSummaryResponse.from(invoice,
                        paymentRepository.findByInvoiceId(invoice.getId())))
                .toList();
    }

    private CustomerResponse toResponse(Customer customer) {
        List<SalesOrder> orders = salesOrderRepository.findByCustomerId(customer.getId());
        BigDecimal revenue = orders.stream()
                .map(SalesOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long invoiceCount = orders.stream()
                .filter(o -> invoiceRepository.findBySalesOrderId(o.getId()).isPresent())
                .count();
        return new CustomerResponse(
                customer.getId(), customer.getName(), customer.getEmail(), customer.getBillingAddress(),
                revenue, orders.size(), (int) invoiceCount);
    }
}