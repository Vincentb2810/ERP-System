package com.nebenprojekt.backend.bestellung;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {

    /** Umsatz (ohne stornierte Aufträge) und Anzahl Aufträge je Kunde. */
    record CustomerTotals(Long customerId, BigDecimal revenue, Long orderCount) {
    }

    record DatedAmount(LocalDate date, BigDecimal amount) {
    }

    String TOTALS_SELECT = """
            select new com.nebenprojekt.backend.bestellung.SalesOrderRepository$CustomerTotals(
                o.customer.id,
                coalesce(sum(case when o.status <> com.nebenprojekt.backend.bestellung.OrderStatus.CANCELLED then o.totalAmount else 0 end), 0),
                count(o))
            from SalesOrder o
            """;

    @Query(TOTALS_SELECT + " group by o.customer.id")
    List<CustomerTotals> totalsPerCustomer();

    @Query(TOTALS_SELECT + " where o.customer.id = :customerId group by o.customer.id")
    Optional<CustomerTotals> totalsForCustomer(Long customerId);

    @Query("select o from SalesOrder o join fetch o.customer order by o.orderDate desc, o.id desc")
    List<SalesOrder> findAllWithCustomer();

    @Query("select o from SalesOrder o join fetch o.customer where o.customer.id = :customerId order by o.orderDate desc, o.id desc")
    List<SalesOrder> findByCustomerWithCustomer(Long customerId);

    @Query("""
            select distinct o from SalesOrder o
            join fetch o.customer join fetch o.user
            left join fetch o.positions p left join fetch p.product
            where o.id = :id
            """)
    Optional<SalesOrder> findDetailById(Long id);

    @Query("select new com.nebenprojekt.backend.bestellung.SalesOrderRepository$DatedAmount(o.orderDate, o.totalAmount) "
            + "from SalesOrder o where o.status <> com.nebenprojekt.backend.bestellung.OrderStatus.CANCELLED")
    List<DatedAmount> findBillableAmounts();
}
