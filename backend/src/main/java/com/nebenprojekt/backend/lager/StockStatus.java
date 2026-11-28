package com.nebenprojekt.backend.lager;

public enum StockStatus {
    IN_STOCK, LOW, OUT_OF_STOCK;

    /** Ab diesem Bestand (einschließlich) gilt ein Artikel als knapp. */
    public static final int LOW_STOCK_THRESHOLD = 10;

    public static StockStatus of(int quantity) {
        if (quantity <= 0) {
            return OUT_OF_STOCK;
        }
        return quantity <= LOW_STOCK_THRESHOLD ? LOW : IN_STOCK;
    }
}
