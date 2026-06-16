package com.investiq.marketdata.service;

import com.investiq.marketdata.client.YahooFinanceClient;
import com.investiq.marketdata.dto.StockDataResponseDTO;
import com.investiq.marketdata.dto.YahooQuoteDTO;
import com.investiq.marketdata.entity.Stock;
import com.investiq.marketdata.entity.StockPrice;
import com.investiq.marketdata.repository.StockRepository;
import com.investiq.marketdata.repository.StockPriceRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MarketDataService {

    private static final Logger logger = LoggerFactory.getLogger(MarketDataService.class);
    private final StockRepository stockRepository;
    private final StockPriceRepository stockPriceRepository;
    private final YahooFinanceClient yahooFinanceClient;

    public MarketDataService(StockRepository stockRepository,
                            StockPriceRepository stockPriceRepository,
                            YahooFinanceClient yahooFinanceClient) {
        this.stockRepository = stockRepository;
        this.stockPriceRepository = stockPriceRepository;
        this.yahooFinanceClient = yahooFinanceClient;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void warmUpMarketData() {
        logger.info("Warming up market data on startup");
        refreshMarketData();
    }

    /**
     * Fetch and store stock price data - runs every 5 minutes
     */
    @Scheduled(fixedRate = 300000) // 5 minutes
    public void refreshMarketData() {
        logger.info("Starting market data refresh");
        
        List<Stock> stocks = stockRepository.findAll();
        for (Stock stock : stocks) {
            try {
                fetchAndStoreStockPrice(stock.getSymbol());
            } catch (Exception e) {
                logger.error("Error fetching data for symbol: {}", stock.getSymbol(), e);
            }
        }
        
        logger.info("Market data refresh completed");
    }

    /**
     * Fetch single stock price and store in database
     */
    public void fetchAndStoreStockPrice(String symbol) {
        Stock stock = stockRepository.findBySymbol(symbol)
                .orElseThrow(() -> new RuntimeException("Stock not found: " + symbol));

        YahooQuoteDTO quote = yahooFinanceClient.getStockQuote(symbol);

        StockPrice stockPrice = new StockPrice();
        stockPrice.setStock(stock);
        stockPrice.setOpenPrice(BigDecimal.valueOf(quote.getRegularMarketOpen()));
        stockPrice.setHighPrice(BigDecimal.valueOf(quote.getRegularMarketDayHigh()));
        stockPrice.setLowPrice(BigDecimal.valueOf(quote.getRegularMarketDayLow()));
        stockPrice.setClosePrice(BigDecimal.valueOf(quote.getRegularMarketPrice()));
        stockPrice.setVolume(quote.getRegularMarketVolume());
        stockPrice.setChangePercent(BigDecimal.valueOf(quote.getRegularMarketChangePercent()));
        stockPrice.setTimestamp(LocalDateTime.now());
        stockPrice.setCreatedAt(LocalDateTime.now());

        stockPriceRepository.save(stockPrice);
        logger.info("Stored price data for symbol: {}", symbol);
    }

    /**
     * Get latest stock data for a symbol
     */
    public StockDataResponseDTO getStockData(String symbol) {
        Stock stock = stockRepository.findBySymbol(symbol)
                .orElseThrow(() -> new RuntimeException("Stock not found: " + symbol));

        StockPrice latestPrice = stockPriceRepository.findLatestBySymbol(symbol)
                .orElseGet(() -> {
                    logger.info("No price data found for {}; fetching now", symbol);
                    fetchAndStoreStockPrice(symbol);
                    return stockPriceRepository.findLatestBySymbol(symbol)
                            .orElseThrow(() -> new RuntimeException("No price data found for symbol: " + symbol));
                });

        return new StockDataResponseDTO(
                stock.getSymbol(),
                stock.getName(),
                latestPrice.getClosePrice().doubleValue(),
                latestPrice.getOpenPrice().doubleValue(),
                latestPrice.getHighPrice().doubleValue(),
                latestPrice.getLowPrice().doubleValue(),
                latestPrice.getVolume(),
                latestPrice.getChangePercent().doubleValue(),
                null, // marketCap - can be added later
                null  // pe - can be added later
        );
    }

    /**
     * Get all stocks with their latest prices
     */
    public List<StockDataResponseDTO> getAllStocksWithPrices() {
        return stockRepository.findAll().stream()
                .map(stock -> {
                    try {
                        return getStockData(stock.getSymbol());
                    } catch (Exception e) {
                        logger.error("Error getting data for stock: {}", stock.getSymbol(), e);
                        return null;
                    }
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }

}
