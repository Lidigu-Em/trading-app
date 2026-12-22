package com.trading.marketdataservice.service;

import com.trading.marketdataservice.dto.StockPriceUpdatedEvent;
import com.trading.marketdataservice.dto.StockPrize;
import com.trading.marketdataservice.entity.Stock;
import com.trading.marketdataservice.repository.MarkDataService;
import com.trading.marketdataservice.repository.StockRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
@RequiredArgsConstructor
public class MarketDataService implements MarkDataService {

    private final StockRepository stockRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private static final  String PRICE_KEY_PREFIX = "stock:price:";
    private final SimpMessagingTemplate messagingTemplate;
    private static final String PRICE_UPDATED_TOPIC = "stock.price.updated";
    private final KafkaTemplate<String, StockPriceUpdatedEvent> kafkaTemplate;
    private final Map<String, StockPrize> stockPrices = new ConcurrentHashMap<>();

    @PostConstruct
    public void initializePrizes() {
        log.info("Loading stock data...");
        List<Stock> stocks = stockRepository.findByActiveTrue();
        if (stocks.isEmpty()) {
            log.warn("No active stocks found");
            return;
        }
        stocks.forEach(stock -> {
            BigDecimal initialPrice = stock.getInitialPrize();
            StockPrize stockPrize = new StockPrize(
                    stock.getSymbol(),
                    stock.getCompanyName(),
                    initialPrice,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    initialPrice,          // high
                    initialPrice,          // low
                    initialPrice,          // open
                    0L,                    // volume
                    LocalDateTime.now()
            );
            stockPrices.put(stock.getSymbol(), stockPrize);
            log.info("loaded stock: {} at {}", stock.getSymbol(), stock.getInitialPrize());
        });
        log.info("Successfully loaded {} active stocks into market data cache",
                stockPrices.size());
    }

    @Scheduled(fixedRateString = "${market.price-update-interval}")
    public void updatePrices() {
        if (stockPrices.isEmpty()){
            log.warn("no stocks loaded..");
            return;
        }
        stockPrices.forEach((symbol, current) -> {
            BigDecimal oldPrice = current.price();
            // Simulate a small price movement between -1% and +1%
            double movement = (Math.random() * 2 - 1) / 100;
            BigDecimal newPrice = oldPrice.multiply(
                    BigDecimal.ONE.add(
                            BigDecimal.valueOf(movement)
                    )
            ).setScale(2, RoundingMode.HALF_UP);

            if (newPrice.compareTo(BigDecimal.ZERO) <= 0) {
                return;
            }
            BigDecimal change = newPrice.subtract(current.open());
            BigDecimal changePercent = change
                    .multiply(BigDecimal.valueOf(100))
                    .divide(current.open(), 2, RoundingMode.HALF_UP);
            StockPrize updated = new StockPrize(
                    current.symbol(),
                    current.companyName(),
                    newPrice,
                    change,
                    changePercent,
                    newPrice.max(current.high()),
                    newPrice.min(current.low()),
                    current.open(),
                    current.volume(),
                    LocalDateTime.now()
            );
            //redis
            redisTemplate.opsForValue().set(
                    PRICE_KEY_PREFIX + symbol, updated
            );
            //websockets
            messagingTemplate.convertAndSend(
                    "/topic/prices" + symbol, updated
            );
            // Publish to Kafka
            StockPriceUpdatedEvent event = new StockPriceUpdatedEvent(
                    updated.symbol(),
                    updated.companyName(),
                    updated.price(),
                    updated.change(),
                    updated.changePercent(),
                    updated.high(),
                    updated.low(),
                    updated.open(),
                    updated.volume(),
                    updated.timestamp()
            );
            kafkaTemplate.send(
                    PRICE_UPDATED_TOPIC,
                    symbol,
                    event
            );
            stockPrices.put(symbol, updated);
            log.info("Updated {} price: {}", symbol, newPrice);
            log.debug("prices updated for {} stocks", stockPrices.size());
        });
    }

    @Override
    public List<StockPrize> getAllPrices() {
        if (stockPrices.isEmpty()) {
            log.warn("No stock prices available");
            return List.of();
        }
        return new ArrayList<>(stockPrices.values());
    }

    @Override
    public StockPrize getPrice(String symbol) {
        String normalizedSymbol = symbol.toUpperCase(Locale.ROOT);
        // 1. Check Redis first
        StockPrize cached = (StockPrize) redisTemplate.opsForValue()
                .get(PRICE_KEY_PREFIX + normalizedSymbol);
        if (cached != null) {
            log.debug("Stock price retrieved from Redis: {}", normalizedSymbol);
            return cached;
        }
        // 2. Fall back to local cache
        StockPrize price = stockPrices.get(normalizedSymbol);
        if (price == null) {
            throw new RuntimeException(
                    "Stock not found: " + normalizedSymbol
            );
        }
        // 3. Populate Redis to avoid another cache miss
        redisTemplate.opsForValue().set(
                PRICE_KEY_PREFIX + normalizedSymbol,
                price
        );
        log.debug("Stock price retrieved from local cache: {}", normalizedSymbol);
        return price;

    }

    @Override
    public List<Stock> getAllStocks() {
        List<Stock> stocks = stockRepository.findAll();
        if (stocks.isEmpty()) {
            log.warn("No stocks found in database");
            return List.of();
        }
        return stocks;
    }
}