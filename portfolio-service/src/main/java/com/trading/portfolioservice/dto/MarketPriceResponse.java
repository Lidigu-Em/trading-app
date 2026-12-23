package com.trading.portfolioservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MarketPriceResponse(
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
