package com.investiq.marketdata.controller;

import com.investiq.marketdata.dto.StockDataResponseDTO;
import com.investiq.marketdata.service.MarketDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/stocks")
public class StockController {

    private static final Logger logger = LoggerFactory.getLogger(StockController.class);
    private final MarketDataService marketDataService;

    public StockController(MarketDataService marketDataService) {
        this.marketDataService = marketDataService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("service", "market-data-service");
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<StockDataResponseDTO>> getAllStocks() {
        logger.info("Fetching all stocks with prices");
        List<StockDataResponseDTO> stocks = marketDataService.getAllStocksWithPrices();
        return ResponseEntity.ok(stocks);
    }

    @GetMapping("/{symbol}")
    public ResponseEntity<StockDataResponseDTO> getStockData(@PathVariable String symbol) {
        logger.info("Fetching stock data for symbol: {}", symbol);
        try {
            StockDataResponseDTO stockData = marketDataService.getStockData(symbol);
            return ResponseEntity.ok(stockData);
        } catch (Exception e) {
            logger.error("Error fetching stock data for symbol: {}", symbol, e);
            throw new RuntimeException("Stock not found: " + symbol);
        }
    }

    @PostMapping("/{symbol}/refresh")
    public ResponseEntity<Map<String, String>> refreshStockPrice(@PathVariable String symbol) {
        logger.info("Manually refreshing stock price for symbol: {}", symbol);
        try {
            marketDataService.fetchAndStoreStockPrice(symbol);
            Map<String, String> response = new HashMap<>();
            response.put("status", "refreshed");
            response.put("symbol", symbol);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error refreshing stock price for symbol: {}", symbol, e);
            throw new RuntimeException("Failed to refresh stock price: " + symbol);
        }
    }

}
