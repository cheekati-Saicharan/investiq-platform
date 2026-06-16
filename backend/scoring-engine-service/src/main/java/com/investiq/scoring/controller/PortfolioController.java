package com.investiq.scoring.controller;

import com.investiq.scoring.dto.*;
import com.investiq.scoring.entity.PortfolioTransaction;
import com.investiq.scoring.service.PortfolioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * PortfolioController
 * REST endpoints for portfolio management.
 */
@RestController
@RequestMapping("/portfolio")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001", "*"})
public class PortfolioController {

    private static final Logger logger = LoggerFactory.getLogger(PortfolioController.class);
    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    /**
     * Create a new portfolio
     * POST /api/scoring/portfolio
     */
    @PostMapping
    public ResponseEntity<PortfolioResponseDTO> createPortfolio(
            @RequestParam String userId,
            @RequestParam String name,
            @RequestParam(defaultValue = "100000") String initialCash) {
        logger.info("Creating portfolio: userId={}, name={}", userId, name);
        try {
            PortfolioResponseDTO portfolio = portfolioService.createPortfolio(
                    userId, 
                    name, 
                    new java.math.BigDecimal(initialCash)
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(portfolio);
        } catch (Exception e) {
            logger.error("Error creating portfolio", e);
            throw new RuntimeException("Failed to create portfolio: " + e.getMessage());
        }
    }

    /**
     * Get portfolio by ID
     * GET /api/scoring/portfolio/{portfolioId}
     */
    @GetMapping("/{portfolioId}")
    public ResponseEntity<PortfolioResponseDTO> getPortfolio(@PathVariable Long portfolioId) {
        logger.info("Fetching portfolio: {}", portfolioId);
        try {
            PortfolioResponseDTO portfolio = portfolioService.getPortfolio(portfolioId);
            return ResponseEntity.ok(portfolio);
        } catch (Exception e) {
            logger.error("Error fetching portfolio: {}", portfolioId, e);
            throw new RuntimeException("Portfolio not found: " + portfolioId);
        }
    }

    /**
     * Get all portfolios for a user
     * GET /api/scoring/portfolio/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PortfolioResponseDTO>> getUserPortfolios(@PathVariable String userId) {
        logger.info("Fetching portfolios for user: {}", userId);
        try {
            List<PortfolioResponseDTO> portfolios = portfolioService.getUserPortfolios(userId);
            return ResponseEntity.ok(portfolios);
        } catch (Exception e) {
            logger.error("Error fetching portfolios for user: {}", userId, e);
            throw new RuntimeException("Failed to fetch portfolios");
        }
    }

    /**
     * Buy stocks in portfolio
     * POST /api/scoring/portfolio/buy
     */
    @PostMapping("/buy")
    public ResponseEntity<PortfolioResponseDTO> buyStock(@RequestBody BuyOrderDTO order) {
        logger.info("Processing buy order: symbol={}, qty={}", order.getSymbol(), order.getQuantity());
        try {
            PortfolioResponseDTO portfolio = portfolioService.buyStock(order);
            return ResponseEntity.ok(portfolio);
        } catch (RuntimeException e) {
            logger.error("Error processing buy order", e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Unexpected error in buy order", e);
            throw new RuntimeException("Failed to process buy order: " + e.getMessage());
        }
    }

    /**
     * Sell stocks from portfolio
     * POST /api/scoring/portfolio/sell
     */
    @PostMapping("/sell")
    public ResponseEntity<PortfolioResponseDTO> sellStock(@RequestBody SellOrderDTO order) {
        logger.info("Processing sell order: symbol={}, qty={}", order.getSymbol(), order.getQuantity());
        try {
            PortfolioResponseDTO portfolio = portfolioService.sellStock(order);
            return ResponseEntity.ok(portfolio);
        } catch (RuntimeException e) {
            logger.error("Error processing sell order", e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Unexpected error in sell order", e);
            throw new RuntimeException("Failed to process sell order: " + e.getMessage());
        }
    }

    /**
     * Get portfolio P&L summary
     * GET /api/scoring/portfolio/{portfolioId}/pnl
     */
    @GetMapping("/{portfolioId}/pnl")
    public ResponseEntity<PortfolioPNLDTO> getPortfolioPNL(@PathVariable Long portfolioId) {
        logger.info("Fetching P&L for portfolio: {}", portfolioId);
        try {
            PortfolioPNLDTO pnl = portfolioService.getPortfolioPNL(portfolioId);
            return ResponseEntity.ok(pnl);
        } catch (Exception e) {
            logger.error("Error fetching P&L for portfolio: {}", portfolioId, e);
            throw new RuntimeException("Failed to fetch P&L for portfolio: " + portfolioId);
        }
    }

    /**
     * Get portfolio transactions
     * GET /api/scoring/portfolio/{portfolioId}/transactions
     */
    @GetMapping("/{portfolioId}/transactions")
    public ResponseEntity<List<PortfolioTransaction>> getTransactions(@PathVariable Long portfolioId) {
        logger.info("Fetching transactions for portfolio: {}", portfolioId);
        try {
            List<PortfolioTransaction> transactions = portfolioService.getPortfolioTransactions(portfolioId);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            logger.error("Error fetching transactions for portfolio: {}", portfolioId, e);
            throw new RuntimeException("Failed to fetch transactions");
        }
    }
}
