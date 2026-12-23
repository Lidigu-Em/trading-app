package com.trading.portfolioservice.repository;

import com.trading.portfolioservice.dto.OrderExecutedEvent;

import java.util.Map;

public interface PortfoService {
    Map<String, Object> getPortfolio(String userId);
    void processOrder(OrderExecutedEvent event);
}
