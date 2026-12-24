package com.trading.marketdataservice.config;

import com.trading.marketdataservice.entity.Stock;
import com.trading.marketdataservice.repository.StockRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final StockRepository stockRepository;

    @Override
    public void run(String... args) {

        if (stockRepository.count() > 0) {
            log.info("Stock data already initialized. Skipping initialization.");
            return;
        }

        List<Stock> stocks = List.of(
                createStock("AAPL", "Apple Inc.", "NASDAQ", "USD", new BigDecimal("195.50")),
                createStock("MSFT", "Microsoft Corporation", "NASDAQ", "USD", new BigDecimal("420.75")),
                createStock("GOOGL", "Alphabet Inc.", "NASDAQ", "USD", new BigDecimal("175.20")),
                createStock("AMZN", "Amazon.com Inc.", "NASDAQ", "USD", new BigDecimal("185.30")),
                createStock("TSLA", "Tesla Inc.", "NASDAQ", "USD", new BigDecimal("250.00")),
                createStock("NVDA", "NVIDIA Corporation", "NASDAQ", "USD", new BigDecimal("135.80")),
                createStock("META", "Meta Platforms Inc.", "NASDAQ", "USD", new BigDecimal("590.40")),
                createStock("NFLX", "Netflix Inc.", "NASDAQ", "USD", new BigDecimal("720.15"))
        );

        stockRepository.saveAll(stocks);

        log.info("Successfully initialized {} stocks.", stocks.size());
    }
    private Stock createStock(
            String symbol,
            String companyName,
            String exchange,
            String currency,
            BigDecimal initialPrice
    ) {
        Stock stock = new Stock();
        stock.setSymbol(symbol);
        stock.setCompanyName(companyName);
        stock.setExchange(exchange);
        stock.setCurrency(currency);
        stock.setInitialPrice(initialPrice);
        stock.setActive(true);

        return stock;
    }
}
