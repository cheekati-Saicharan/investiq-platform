package com.investiq.scoring.service;

import com.investiq.scoring.dto.ScoreUpdateMessageDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * ScoreStreamService
 * Broadcasts real-time score updates to WebSocket subscribers.
 * Purpose: Push score changes to frontend without polling.
 */
@Service
public class ScoreStreamService {

    private static final Logger logger = LoggerFactory.getLogger(ScoreStreamService.class);

    private final SimpMessagingTemplate messagingTemplate;

    public ScoreStreamService(ObjectProvider<SimpMessagingTemplate> messagingTemplateProvider) {
        this.messagingTemplate = messagingTemplateProvider.getIfAvailable();
    }

    /**
     * Broadcast score update to all subscribers
     * Topic: /topic/scores/{symbol}
     */
    public void publishScoreUpdate(String symbol, ScoreUpdateMessageDTO scoreUpdate) {
        try {
            if (messagingTemplate == null) {
                logger.debug("WebSocket messaging is unavailable; skipping score update for {}", symbol);
                return;
            }
            logger.debug("Publishing score update for {}: {}", symbol, scoreUpdate.getScore());

            // Send to specific symbol topic (for single-stock subscribers)
            messagingTemplate.convertAndSend(
                    "/topic/scores/" + symbol,
                    scoreUpdate
            );

            logger.debug("Score update published for {}", symbol);
        } catch (Exception e) {
            logger.error("Error publishing score update for {}", symbol, e);
        }
    }

    /**
     * Broadcast score update to all subscribers (general feed)
     * Topic: /topic/scores/all
     */
    public void publishScoreUpdateToAll(ScoreUpdateMessageDTO scoreUpdate) {
        try {
            if (messagingTemplate == null) {
                logger.debug("WebSocket messaging is unavailable; skipping score update broadcast");
                return;
            }
            logger.debug("Publishing score update to all subscribers: {}", scoreUpdate.getSymbol());

            messagingTemplate.convertAndSend(
                    "/topic/scores/all",
                    scoreUpdate
            );

            logger.debug("Score update published to all subscribers");
        } catch (Exception e) {
            logger.error("Error publishing score update to all subscribers", e);
        }
    }

    /**
     * Broadcast batch score updates to all subscribers
     * Used after scoreAllStocks() completes
     * Topic: /topic/batch/scores
     */
    public void publishBatchUpdate(BatchScoreUpdateDTO batchUpdate) {
        try {
            if (messagingTemplate == null) {
                logger.debug("WebSocket messaging is unavailable; skipping batch update");
                return;
            }
            logger.debug("Publishing batch update with {} scores", batchUpdate.getScores().size());

            messagingTemplate.convertAndSend(
                    "/topic/batch/scores",
                    batchUpdate
            );

            logger.debug("Batch update published");
        } catch (Exception e) {
            logger.error("Error publishing batch update", e);
        }
    }

    /**
     * Publish health check message to verify connection
     */
    public void publishHealthCheck() {
        try {
            if (messagingTemplate == null) {
                logger.debug("WebSocket messaging is unavailable; skipping health check");
                return;
            }
            HealthCheckMessageDTO healthCheck = new HealthCheckMessageDTO(
                    "OK",
                    System.currentTimeMillis()
            );

            messagingTemplate.convertAndSend(
                    "/topic/health",
                    healthCheck
            );

            logger.debug("Health check published");
        } catch (Exception e) {
            logger.error("Error publishing health check", e);
        }
    }

    /**
     * Inner class for batch updates
     */
    public static class BatchScoreUpdateDTO {
        private java.util.List<ScoreUpdateMessageDTO> scores;
        private String timestamp;

        public BatchScoreUpdateDTO() {
        }

        public BatchScoreUpdateDTO(java.util.List<ScoreUpdateMessageDTO> scores) {
            this.scores = scores;
            this.timestamp = java.time.LocalDateTime.now().toString();
        }

        public java.util.List<ScoreUpdateMessageDTO> getScores() {
            return scores;
        }

        public void setScores(java.util.List<ScoreUpdateMessageDTO> scores) {
            this.scores = scores;
        }

        public String getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(String timestamp) {
            this.timestamp = timestamp;
        }
    }

    /**
     * Inner class for health checks
     */
    public static class HealthCheckMessageDTO {
        private String status;
        private Long timestamp;

        public HealthCheckMessageDTO() {
        }

        public HealthCheckMessageDTO(String status, Long timestamp) {
            this.status = status;
            this.timestamp = timestamp;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public Long getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(Long timestamp) {
            this.timestamp = timestamp;
        }
    }
}
