package com.investiq.marketdata.repository;

import com.investiq.marketdata.entity.StockPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface StockPriceRepository extends JpaRepository<StockPrice, Long> {

    Optional<StockPrice> findTopByStockIdOrderByTimestampDesc(Long stockId);

    Optional<StockPrice> findTopByStockSymbolOrderByTimestampDesc(String symbol);

    default Optional<StockPrice> findLatestByStockId(Long stockId) {
        return findTopByStockIdOrderByTimestampDesc(stockId);
    }

    @Query("SELECT sp FROM StockPrice sp WHERE sp.stock.id = :stockId AND sp.timestamp >= :startDate ORDER BY sp.timestamp DESC")
    List<StockPrice> findByStockIdAndDateRange(@Param("stockId") Long stockId, @Param("startDate") LocalDateTime startDate);

    default Optional<StockPrice> findLatestBySymbol(String symbol) {
        return findTopByStockSymbolOrderByTimestampDesc(symbol);
    }
}
