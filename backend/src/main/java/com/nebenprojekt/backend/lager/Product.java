package com.nebenprojekt.backend.lager;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String articleNumber;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal netPrice;

    @OneToOne(mappedBy = "product", fetch = FetchType.LAZY)
    private Stock stock;

    protected Product() {
    }

    public Long getId() {
        return id;
    }

    public String getArticleNumber() {
        return articleNumber;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getNetPrice() {
        return netPrice;
    }

    /** Lagerbestand; 0, falls für das Produkt noch kein Bestand angelegt ist. */
    public int getStockQuantity() {
        return stock == null ? 0 : stock.getQuantity();
    }
}
