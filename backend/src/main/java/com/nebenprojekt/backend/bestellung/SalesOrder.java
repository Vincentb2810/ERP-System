package com.nebenprojekt.backend.bestellung;

import com.nebenprojekt.backend.benutzer.AppUser;
import com.nebenprojekt.backend.kunde.Customer;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sales_order")
public class SalesOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate orderDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /** Benutzer, der den Auftrag angelegt hat. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @OneToMany(mappedBy = "salesOrder", fetch = FetchType.LAZY)
    @OrderBy("id")
    private List<OrderPosition> positions = new ArrayList<>();

    protected SalesOrder() {
    }

    /** Lesbare Auftragsnummer, z. B. AU-0007. */
    public String getOrderNumber() {
        return "AU-%04d".formatted(id);
    }

    public Long getId() {
        return id;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Customer getCustomer() {
        return customer;
    }

    public AppUser getUser() {
        return user;
    }

    public List<OrderPosition> getPositions() {
        return positions;
    }
}
