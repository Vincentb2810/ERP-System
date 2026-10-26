package com.nebenprojekt.backend.lager;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "article_number", nullable = false, unique = true, length = 50)
    private String articleNumber;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "net_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal netPrice;

    protected Product() {
    }

    public Product(String articleNumber, String name, BigDecimal netPrice) {
        this.articleNumber = articleNumber;
        this.name = name;
        this.netPrice = netPrice;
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

    public void setArticleNumber(String articleNumber) {
        this.articleNumber = articleNumber;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setNetPrice(BigDecimal netPrice) {
        this.netPrice = netPrice;
    }
}