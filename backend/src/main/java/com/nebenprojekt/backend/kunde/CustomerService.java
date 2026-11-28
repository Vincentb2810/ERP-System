package com.nebenprojekt.backend.kunde;

import com.nebenprojekt.backend.bestellung.SalesOrderRepository;
import com.nebenprojekt.backend.bestellung.SalesOrderRepository.CustomerTotals;
import com.nebenprojekt.backend.rechnung.InvoiceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CustomerService {

    private static final CustomerTotals NO_ORDERS = new CustomerTotals(null, BigDecimal.ZERO, 0L);

    private final CustomerRepository customerRepository;
    private final SalesOrderRepository orderRepository;
    private final InvoiceRepository invoiceRepository;

    public CustomerService(CustomerRepository customerRepository, SalesOrderRepository orderRepository,
            InvoiceRepository invoiceRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.invoiceRepository = invoiceRepository;
    }

    public List<CustomerResponse> findAll() {
        // Kennzahlen mit zwei Aggregat-Abfragen statt einer Abfrage pro Kunde
        Map<Long, CustomerTotals> totals = orderRepository.totalsPerCustomer().stream()
                .collect(Collectors.toMap(CustomerTotals::customerId, Function.identity()));
        Map<Long, Long> invoiceCounts = invoiceRepository.countPerCustomer().stream()
                .collect(Collectors.toMap(InvoiceRepository.CustomerCount::customerId,
                        InvoiceRepository.CustomerCount::count));

        return customerRepository.findAllSorted().stream()
                .map(c -> toResponse(c, totals.getOrDefault(c.getId(), NO_ORDERS),
                        invoiceCounts.getOrDefault(c.getId(), 0L)))
                .toList();
    }

    public CustomerResponse findById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Kunde nicht gefunden"));
        CustomerTotals totals = orderRepository.totalsForCustomer(id).orElse(NO_ORDERS);
        return toResponse(customer, totals, invoiceRepository.countBySalesOrderCustomerId(id));
    }

    private CustomerResponse toResponse(Customer c, CustomerTotals totals, long invoiceCount) {
        return new CustomerResponse(c.getId(), c.getName(), c.getEmail(), c.getBillingAddress(),
                totals.revenue(), totals.orderCount(), invoiceCount);
    }
}
