package com.trading.marketdataservice.repository;

import com.trading.marketdataservice.dto.StockPrize;
import com.trading.marketdataservice.entity.Stock;

import java.util.List;

public interface MarkDataService {

    List<StockPrize> getAllPrices();

    StockPrize getPrice(String symbol);

    List<Stock> getAllStocks();
}
