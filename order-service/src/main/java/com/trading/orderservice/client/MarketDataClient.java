package com.trading.orderservice.client;

import com.trading.orderservice.dto.MarketPriceResponse;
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
