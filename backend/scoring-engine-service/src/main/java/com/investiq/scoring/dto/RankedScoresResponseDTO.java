package com.investiq.scoring.dto;

import java.util.List;

public class RankedScoresResponseDTO {

    private List<StockScoreResponseDTO> buyCandidates;
    private List<StockScoreResponseDTO> holdCandidates;
    private List<StockScoreResponseDTO> sellCandidates;
    private Long generatedAt;

    public RankedScoresResponseDTO() {
        this.generatedAt = System.currentTimeMillis();
    }

    public RankedScoresResponseDTO(List<StockScoreResponseDTO> buyCandidates,
                                  List<StockScoreResponseDTO> holdCandidates,
                                  List<StockScoreResponseDTO> sellCandidates) {
        this.buyCandidates = buyCandidates;
        this.holdCandidates = holdCandidates;
        this.sellCandidates = sellCandidates;
        this.generatedAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public List<StockScoreResponseDTO> getBuyCandidates() {
        return buyCandidates;
    }

    public void setBuyCandidates(List<StockScoreResponseDTO> buyCandidates) {
        this.buyCandidates = buyCandidates;
    }

    public List<StockScoreResponseDTO> getHoldCandidates() {
        return holdCandidates;
    }

    public void setHoldCandidates(List<StockScoreResponseDTO> holdCandidates) {
        this.holdCandidates = holdCandidates;
    }

    public List<StockScoreResponseDTO> getSellCandidates() {
        return sellCandidates;
    }

    public void setSellCandidates(List<StockScoreResponseDTO> sellCandidates) {
        this.sellCandidates = sellCandidates;
    }

    public Long getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(Long generatedAt) {
        this.generatedAt = generatedAt;
    }

}
