package com.trading.marketdataservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StockPrize(
        @NotNull(message = "Stock symbol is required")
        String symbol,
        String companyName,
        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than zero")
        BigDecimal price,
        BigDecimal change,
        BigDecimal changePercent,
        BigDecimal high,
        BigDecimal low,
        BigDecimal open,
        @PositiveOrZero(message = "Volume cannot be negative")
        long volume,
        LocalDateTime timestamp
) {
}
