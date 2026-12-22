package com.trading.marketdataservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StockPriceUpdatedEvent(
        String symbol,
        String companyName,
        BigDecimal price,
        BigDecimal change,
        BigDecimal changePercent,
        BigDecimal high,
        BigDecimal low,
        BigDecimal open,
        long volume,
        LocalDateTime timestamp
) {
}
