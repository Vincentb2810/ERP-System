package com.nebenprojekt.backend.kunde;

import com.nebenprojekt.backend.bestellung.OrderService;
import com.nebenprojekt.backend.bestellung.OrderSummaryResponse;
import com.nebenprojekt.backend.rechnung.InvoiceResponse;
import com.nebenprojekt.backend.rechnung.InvoiceService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final OrderService orderService;
    private final InvoiceService invoiceService;

    public CustomerController(CustomerService customerService, OrderService orderService,
            InvoiceService invoiceService) {
        this.customerService = customerService;
        this.orderService = orderService;
        this.invoiceService = invoiceService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CUSTOMER_READ')")
    public List<CustomerResponse> getAll() {
        return customerService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('CUSTOMER_READ')")
    public CustomerResponse getOne(@PathVariable Long id) {
        return customerService.findById(id);
    }

    @GetMapping("/{id}/orders")
    @PreAuthorize("hasAuthority('CUSTOMER_READ') and hasAuthority('ORDER_READ')")
    public List<OrderSummaryResponse> getOrders(@PathVariable Long id) {
        return orderService.findByCustomer(id);
    }

    @GetMapping("/{id}/invoices")
    @PreAuthorize("hasAuthority('CUSTOMER_READ') and hasAuthority('INVOICE_READ')")
    public List<InvoiceResponse> getInvoices(@PathVariable Long id) {
        return invoiceService.findByCustomer(id);
    }
}
