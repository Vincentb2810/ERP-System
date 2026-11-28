package com.nebenprojekt.backend.lager;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StockStatusTest {

    @Test
    void bestandsgrenzen() {
        assertThat(StockStatus.of(0)).isEqualTo(StockStatus.OUT_OF_STOCK);
        assertThat(StockStatus.of(1)).isEqualTo(StockStatus.LOW);
        assertThat(StockStatus.of(StockStatus.LOW_STOCK_THRESHOLD)).isEqualTo(StockStatus.LOW);
        assertThat(StockStatus.of(StockStatus.LOW_STOCK_THRESHOLD + 1)).isEqualTo(StockStatus.IN_STOCK);
    }
}
