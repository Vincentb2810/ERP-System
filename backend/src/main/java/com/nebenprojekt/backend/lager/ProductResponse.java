package com.nebenprojekt.backend.lager;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String articleNumber,
        String name,
        BigDecimal netPrice,
        int stockQuantity,
        StockStatus stockStatus) {

    public static ProductResponse from(Product p) {
        int quantity = p.getStockQuantity();
        return new ProductResponse(p.getId(), p.getArticleNumber(), p.getName(), p.getNetPrice(), quantity,
                StockStatus.of(quantity));
    }
}
