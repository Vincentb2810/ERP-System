package com.nebenprojekt.backend.rechnung;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    record CustomerCount(Long customerId, Long count) {
    }

    @Query("select new com.nebenprojekt.backend.rechnung.InvoiceRepository$CustomerCount(i.salesOrder.customer.id, count(i)) "
            + "from Invoice i group by i.salesOrder.customer.id")
    List<CustomerCount> countPerCustomer();

    long countBySalesOrderCustomerId(Long customerId);

    @Query("select i from Invoice i join fetch i.salesOrder o join fetch o.customer order by i.invoiceDate desc, i.id desc")
    List<Invoice> findAllWithCustomer();

    @Query("select i from Invoice i join fetch i.salesOrder o join fetch o.customer "
            + "where o.customer.id = :customerId order by i.invoiceDate desc, i.id desc")
    List<Invoice> findByCustomerWithCustomer(Long customerId);
}
