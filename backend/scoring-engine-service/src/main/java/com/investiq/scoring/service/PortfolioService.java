package com.investiq.scoring.service;

import com.investiq.scoring.dto.*;
import com.investiq.scoring.entity.Portfolio;
import com.investiq.scoring.entity.PortfolioHolding;
import com.investiq.scoring.entity.PortfolioTransaction;
import com.investiq.scoring.repository.PortfolioRepository;
import com.investiq.scoring.repository.PortfolioHoldingRepository;
import com.investiq.scoring.repository.PortfolioTransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * PortfolioService
 * Business logic for portfolio management.
 * Purpose: Handle buy/sell operations and P&L calculations.
 */
@Service
@Transactional
public class PortfolioService {

    private static final Logger logger = LoggerFactory.getLogger(PortfolioService.class);

    private final PortfolioRepository portfolioRepository;
    private final PortfolioHoldingRepository holdingRepository;
    private final PortfolioTransactionRepository transactionRepository;

    public PortfolioService(PortfolioRepository portfolioRepository,
                           PortfolioHoldingRepository holdingRepository,
                           PortfolioTransactionRepository transactionRepository) {
        this.portfolioRepository = portfolioRepository;
        this.holdingRepository = holdingRepository;
        this.transactionRepository = transactionRepository;
    }

    /**
     * Create a new portfolio for a user
     */
    public PortfolioResponseDTO createPortfolio(String userId, String name, BigDecimal initialCash) {
        logger.info("Creating portfolio '{}' for user '{}'", name, userId);

        if (portfolioRepository.existsByUserIdAndName(userId, name)) {
            throw new RuntimeException("Portfolio '" + name + "' already exists for user: " + userId);
        }

        Portfolio portfolio = new Portfolio(userId, name, initialCash);
        Portfolio saved = portfolioRepository.save(portfolio);

        logger.info("Portfolio created with ID: {}", saved.getId());

        return convertToDTO(saved);
    }

    /**
     * Get portfolio by ID
     */
    @Transactional(readOnly = true)
    public PortfolioResponseDTO getPortfolio(Long portfolioId) {
        logger.info("Fetching portfolio: {}", portfolioId);

        Portfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new RuntimeException("Portfolio not found: " + portfolioId));

        return convertToDTO(portfolio);
    }

    /**
     * Get all portfolios for a user
     */
    @Transactional(readOnly = true)
    public List<PortfolioResponseDTO> getUserPortfolios(String userId) {
        logger.info("Fetching portfolios for user: {}", userId);

        List<Portfolio> portfolios = portfolioRepository.findByUserId(userId);

        return portfolios.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    /**
     * Buy stocks - add to portfolio holding or create new holding
     */
    public PortfolioResponseDTO buyStock(BuyOrderDTO order) {
        logger.info("Processing BUY order: {} qty={} price={}", 
                order.getSymbol(), order.getQuantity(), order.getPrice());

        Portfolio portfolio = portfolioRepository.findById(order.getPortfolioId())
                .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        // Validate cash balance
        BigDecimal totalCost = order.getPrice().multiply(BigDecimal.valueOf(order.getQuantity()));
        if (portfolio.getCashBalance().compareTo(totalCost) < 0) {
            throw new RuntimeException("Insufficient cash balance. Required: " + totalCost + 
                    ", Available: " + portfolio.getCashBalance());
        }

        // Update or create holding
        PortfolioHolding holding = holdingRepository
                .findByPortfolioIdAndSymbol(portfolio.getId(), order.getSymbol())
                .orElse(null);

        if (holding != null) {
            // Existing holding - update average cost
            BigDecimal totalValue = holding.getTotalCost().add(totalCost);
            Integer totalQty = holding.getQuantity() + order.getQuantity();
            BigDecimal newAverageCost = totalValue.divide(BigDecimal.valueOf(totalQty), 2, java.math.RoundingMode.HALF_UP);

            holding.setQuantity(totalQty);
            holding.setAverageCost(newAverageCost);
            holding.setTotalCost(totalValue);
            holding.setCurrentPrice(order.getPrice());
            holding.setCurrentValue(order.getPrice().multiply(BigDecimal.valueOf(totalQty)));

            logger.debug("Updated holding for {}: qty={}, avgCost={}", 
                    order.getSymbol(), totalQty, newAverageCost);
        } else {
            // New holding
            holding = new PortfolioHolding(
                    portfolio,
                    order.getSymbol(),
                    order.getQuantity(),
                    order.getPrice(),
                    order.getPrice()
            );
            logger.debug("Created new holding for {}: qty={}, cost={}", 
                    order.getSymbol(), order.getQuantity(), order.getPrice());
        }

        holdingRepository.save(holding);

        // Record transaction
        PortfolioTransaction transaction = new PortfolioTransaction(
                portfolio,
                order.getSymbol(),
                "BUY",
                order.getQuantity(),
                order.getPrice()
        );
        transactionRepository.save(transaction);

        // Update portfolio cash balance
        portfolio.setCashBalance(portfolio.getCashBalance().subtract(totalCost));

        // Recalculate portfolio value
        recalculatePortfolioValue(portfolio);

        portfolioRepository.save(portfolio);

        logger.info("BUY order processed successfully");

        return convertToDTO(portfolio);
    }

    /**
     * Sell stocks - reduce holding or remove if quantity becomes zero
     */
    public PortfolioResponseDTO sellStock(SellOrderDTO order) {
        logger.info("Processing SELL order: {} qty={} price={}", 
                order.getSymbol(), order.getQuantity(), order.getPrice());

        Portfolio portfolio = portfolioRepository.findById(order.getPortfolioId())
                .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        PortfolioHolding holding = holdingRepository
                .findByPortfolioIdAndSymbol(portfolio.getId(), order.getSymbol())
                .orElseThrow(() -> new RuntimeException("No holding found for symbol: " + order.getSymbol()));

        // Validate quantity
        if (holding.getQuantity() < order.getQuantity()) {
            throw new RuntimeException("Insufficient quantity. Have: " + holding.getQuantity() + 
                    ", Want to sell: " + order.getQuantity());
        }

        // Calculate sale proceeds
        BigDecimal saleProceeds = order.getPrice().multiply(BigDecimal.valueOf(order.getQuantity()));

        // Update holding
        Integer newQty = holding.getQuantity() - order.getQuantity();

        if (newQty == 0) {
            // Remove holding
            holdingRepository.delete(holding);
            logger.debug("Removed holding for {} (quantity became 0)", order.getSymbol());
        } else {
            // Update quantity and value
            holding.setQuantity(newQty);
            holding.setCurrentPrice(order.getPrice());
            holding.setCurrentValue(order.getPrice().multiply(BigDecimal.valueOf(newQty)));
            holdingRepository.save(holding);
            logger.debug("Updated holding for {}: qty={}", order.getSymbol(), newQty);
        }

        // Record transaction
        PortfolioTransaction transaction = new PortfolioTransaction(
                portfolio,
                order.getSymbol(),
                "SELL",
                order.getQuantity(),
                order.getPrice()
        );
        transactionRepository.save(transaction);

        // Update cash balance
        portfolio.setCashBalance(portfolio.getCashBalance().add(saleProceeds));

        // Recalculate portfolio value
        recalculatePortfolioValue(portfolio);

        portfolioRepository.save(portfolio);

        logger.info("SELL order processed successfully");

        return convertToDTO(portfolio);
    }

    /**
     * Get portfolio P&L summary
     */
    @Transactional(readOnly = true)
    public PortfolioPNLDTO getPortfolioPNL(Long portfolioId) {
        logger.info("Calculating P&L for portfolio: {}", portfolioId);

        Portfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        List<PortfolioHolding> holdings = holdingRepository.findByPortfolioId(portfolioId);

        BigDecimal totalInvested = BigDecimal.ZERO;
        BigDecimal currentValue = BigDecimal.ZERO;
        List<PortfolioPNLDTO.HoldingPNL> holdingPNLs = new ArrayList<>();

        for (PortfolioHolding holding : holdings) {
            totalInvested = totalInvested.add(holding.getTotalCost());
            currentValue = currentValue.add(holding.getCurrentValue());

            BigDecimal gain = holding.getGain();
            Double gainPercent = holding.getGainPercent();

            holdingPNLs.add(new PortfolioPNLDTO.HoldingPNL(
                    holding.getSymbol(),
                    holding.getQuantity(),
                    holding.getAverageCost(),
                    holding.getCurrentPrice(),
                    gain,
                    gainPercent
            ));
        }

        PortfolioPNLDTO pnl = new PortfolioPNLDTO(
                portfolioId,
                portfolio.getName(),
                totalInvested,
                currentValue,
                portfolio.getCashBalance()
        );

        pnl.setHoldingPNLs(holdingPNLs);

        logger.info("P&L Calculated: totalGain={}, gainPercent={}%", 
                pnl.getTotalGain(), pnl.getGainPercent());

        return pnl;
    }

    /**
     * Get portfolio transactions
     */
    @Transactional(readOnly = true)
    public List<PortfolioTransaction> getPortfolioTransactions(Long portfolioId) {
        logger.info("Fetching transactions for portfolio: {}", portfolioId);

        return transactionRepository.findByPortfolioIdOrderByTransactionDateDesc(portfolioId);
    }

    /**
     * Recalculate portfolio total value
     */
    private void recalculatePortfolioValue(Portfolio portfolio) {
        List<PortfolioHolding> holdings = holdingRepository.findByPortfolioId(portfolio.getId());

        BigDecimal holdingsValue = holdings.stream()
                .map(PortfolioHolding::getCurrentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalValue = holdingsValue.add(portfolio.getCashBalance());
        portfolio.setTotalValue(totalValue);

        logger.debug("Portfolio {} value recalculated: {}", portfolio.getId(), totalValue);
    }

    /**
     * Convert Portfolio entity to DTO
     */
    private PortfolioResponseDTO convertToDTO(Portfolio portfolio) {
        List<PortfolioHolding> holdings = holdingRepository.findByPortfolioId(portfolio.getId());

        List<PortfolioHoldingDTO> holdingDTOs = holdings.stream()
                .map(h -> new PortfolioHoldingDTO(
                        h.getSymbol(),
                        h.getQuantity(),
                        h.getAverageCost(),
                        h.getCurrentPrice(),
                        h.getTotalCost(),
                        h.getCurrentValue()
                ))
                .collect(Collectors.toList());

        PortfolioResponseDTO dto = new PortfolioResponseDTO(
                portfolio.getId(),
                portfolio.getUserId(),
                portfolio.getName(),
                portfolio.getTotalValue(),
                portfolio.getCashBalance(),
                holdingDTOs
        );

        // Calculate total gain
        BigDecimal totalCost = holdings.stream()
                .map(PortfolioHolding::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal holdingsValue = holdings.stream()
                .map(PortfolioHolding::getCurrentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalGain = holdingsValue.subtract(totalCost);
        Double gainPercent = totalCost.signum() != 0 ?
            totalGain.multiply(BigDecimal.valueOf(100))
                .divide(totalCost, 2, java.math.RoundingMode.HALF_UP)
                .doubleValue() : 0.0;

        dto.setTotalGain(totalGain);
        dto.setGainPercent(gainPercent);

        return dto;
    }
}
