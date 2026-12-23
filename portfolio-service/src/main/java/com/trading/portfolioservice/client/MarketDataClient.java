package com.trading.portfolioservice.client;

import com.trading.portfolioservice.dto.MarketPriceResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "market-data-service")
public interface MarketDataClient {

    @GetMapping("/stocks/{symbol}")
    MarketPriceResponse getStockPrice(
            @PathVariable("symbol") String symbol
    );
}
