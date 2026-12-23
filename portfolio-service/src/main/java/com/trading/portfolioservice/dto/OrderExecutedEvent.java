package com.trading.portfolioservice.dto;

import java.math.BigDecimal;

public record OrderExecutedEvent(
        String orderId,
        String userId,
        String symbol,
        String orderType,
        BigDecimal quantity,
        BigDecimal executedPrice
) {
}
