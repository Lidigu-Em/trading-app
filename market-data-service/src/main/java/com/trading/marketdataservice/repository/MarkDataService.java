package com.trading.marketdataservice.repository;

import com.trading.marketdataservice.dto.StockPrice;
import com.trading.marketdataservice.entity.Stock;

import java.util.List;

public interface MarkDataService {

    List<StockPrice> getAllPrices();

    StockPrice getPrice(String symbol);

    List<Stock> getAllStocks();
}
