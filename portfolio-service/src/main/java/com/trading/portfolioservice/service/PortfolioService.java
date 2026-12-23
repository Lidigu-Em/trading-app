
package com.trading.portfolioservice.service;

import com.trading.portfolioservice.client.MarketDataClient;
import com.trading.portfolioservice.dto.MarketPriceResponse;
import com.trading.portfolioservice.dto.OrderExecutedEvent;
import com.trading.portfolioservice.entity.Holding;
import com.trading.portfolioservice.repository.HoldingRepository;
import com.trading.portfolioservice.repository.PortfoService;

import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class PortfolioService implements PortfoService {

    private final HoldingRepository holdingRepository;
    private final MarketDataClient marketDataClient;

    @Override
    public Map<String, Object> getPortfolio(String userId) {
        log.info("Fetching portfolio for user: {}", userId);
        List<Holding> holdings =
                holdingRepository.findByUserId(userId);

        BigDecimal totalInvestment = BigDecimal.ZERO;
        BigDecimal currentMarketValue = BigDecimal.ZERO;

        List<Map<String, Object>> stockHoldings = new ArrayList<>();

        for (Holding holding : holdings) {

            BigDecimal quantity = holding.getQuantity();
            BigDecimal averageBuyPrice = holding.getAverageBuyPrice();

            // Fetch latest stock price
            MarketPriceResponse stockPrice =
                    marketDataClient.getStockPrice(holding.getSymbol());
            BigDecimal currentPrice = stockPrice.price();
            // Calculate investment and market value
            BigDecimal investment =
                    quantity.multiply(averageBuyPrice);
            BigDecimal marketValue =
                    quantity.multiply(currentPrice);

            // Individual stock P&L
            BigDecimal profitLoss =
                    marketValue.subtract(investment);

            BigDecimal profitLossPercentage =
                    investment.compareTo(BigDecimal.ZERO) > 0
                            ? profitLoss.multiply(BigDecimal.valueOf(100))
                            .divide(investment, 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;

            totalInvestment = totalInvestment.add(investment);

            currentMarketValue =
                    currentMarketValue.add(marketValue);

            Map<String, Object> stock = new HashMap<>();

            stock.put("symbol", holding.getSymbol());
            stock.put("quantity", quantity);
            stock.put("averageBuyPrice", averageBuyPrice);
            stock.put("currentPrice", currentPrice);
            stock.put("investment", investment);
            stock.put("marketValue", marketValue);
            stock.put("profitLoss", profitLoss);
            stock.put("profitLossPercentage", profitLossPercentage);

            stockHoldings.add(stock);
        }

        // Overall portfolio P&L
        BigDecimal totalProfitLoss =
                currentMarketValue.subtract(totalInvestment);

        BigDecimal totalProfitLossPercentage =
                totalInvestment.compareTo(BigDecimal.ZERO) > 0
                        ? totalProfitLoss.multiply(BigDecimal.valueOf(100))
                        .divide(totalInvestment, 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;

        Map<String, Object> response = new HashMap<>();

        response.put("userId", userId);
        response.put("holdings", stockHoldings);
        response.put("totalStocks", holdings.size());
        response.put("totalInvestment", totalInvestment);
        response.put("currentMarketValue", currentMarketValue);
        response.put("totalProfitLoss", totalProfitLoss);
        response.put("totalProfitLossPercentage", totalProfitLossPercentage);

        log.info(
                "Portfolio calculated for user {}: investment={}, marketValue={}, P&L={}",
                userId,
                totalInvestment,
                currentMarketValue,
                totalProfitLoss
        );

        return response;
    }

    @Override
    @Transactional
    public void processOrder(OrderExecutedEvent event) {

        log.info(
                "Processing executed order: {} for user: {}",
                event.orderId(),
                event.userId()
        );
        String orderType = event.orderType().toUpperCase(Locale.ROOT);

        BigDecimal executedQuantity = event.quantity();
        BigDecimal executedPrice = event.executedPrice();

        // Validate order values
        if (executedQuantity == null ||
                executedPrice == null ||
                executedQuantity.compareTo(BigDecimal.ZERO) <= 0 ||
                executedPrice.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Order quantity and executed price must be positive"
            );
        }
        Holding holding = holdingRepository
                .findByUserIdAndSymbol(
                        event.userId(),
                        event.symbol()
                )
                .orElse(null);

        switch (orderType) {
            // BUY ORDER
            case "BUY" -> {

                if (holding == null) {

                    holding = new Holding();

                    holding.setUserId(event.userId());
                    holding.setSymbol(event.symbol());
                    holding.setQuantity(executedQuantity);
                    holding.setAverageBuyPrice(executedPrice);

                } else {
                    BigDecimal existingQuantity =
                            holding.getQuantity();

                    BigDecimal existingInvestment =
                            existingQuantity.multiply(
                                    holding.getAverageBuyPrice()
                            );

                    BigDecimal newInvestment =
                            executedQuantity.multiply(executedPrice);

                    BigDecimal totalQuantity =
                            existingQuantity.add(executedQuantity);

                    // Weighted average purchase price
                    BigDecimal newAveragePrice =
                            existingInvestment.add(newInvestment)
                                    .divide(
                                            totalQuantity,
                                            4,
                                            RoundingMode.HALF_UP
                                    );

                    holding.setQuantity(totalQuantity);
                    holding.setAverageBuyPrice(newAveragePrice);
                }
                holdingRepository.save(holding);

                log.info(
                        "BUY order processed. Symbol: {}, Quantity: {}",
                        event.symbol(),
                        executedQuantity
                );
            }
            // SELL ORDER
            case "SELL" -> {

                if (holding == null) {
                    throw new IllegalStateException(
                            "Cannot sell stock not present in portfolio: "
                                    + event.symbol()
                    );
                }

                BigDecimal remainingQuantity =
                        holding.getQuantity().subtract(executedQuantity);

                if (remainingQuantity.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalStateException(
                            "Insufficient holdings for SELL order: "
                                    + event.symbol()
                    );
                }

                if (remainingQuantity.compareTo(BigDecimal.ZERO) == 0) {

                    holdingRepository.delete(holding);

                } else {

                    holding.setQuantity(remainingQuantity);

                    // Average purchase price remains unchanged after selling.
                    holdingRepository.save(holding);
                }

                log.info(
                        "SELL order processed. Symbol: {}, Quantity: {}",
                        event.symbol(),
                        executedQuantity
                );
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported order type: " + orderType
            );
        }
    }
}
