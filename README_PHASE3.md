# InvestIQ Platform - Phase 3: Complete Scoring Engine

A full-stack stock analysis and scoring platform with advanced technical and fundamental analysis using deterministic algorithms.

## 🎯 Project Overview

**InvestIQ** converts raw market data into investment intelligence through:
- **Real-time OHLC data** aggregation from market sources
- **Technical analysis** using RSI, MACD, moving averages, volume
- **Fundamental analysis** using P/E, ROE, debt ratios, growth metrics
- **Deterministic scoring** combining both approaches
- **Investment signals** (BUY/HOLD/SELL) with confidence scores

## Architecture

```
investiq-platform/
├── backend/
│   ├── market-data-service/          # Stock data aggregation (Spring Boot - Port 8001)
│   └── scoring-engine-service/       # Scoring & intelligence (Spring Boot - Port 8002)
├── frontend/                          # Next.js dashboard (Port 3000)
├── postgres/                          # Database (Port 5432)
└── docker-compose.yml                 # Full orchestration
```

## Services

### 1️⃣ Market Data Service (Port 8001)

**Purpose:** Aggregates stock prices and metadata

**Components:**
- `YahooFinanceClient` - Simulated market data fetcher (ready for real API)
- `MarketDataService` - Business logic with automatic scheduling
- `StockPriceRepository` - OHLC data persistence

**Features:**
- ✅ Auto-refresh every 5 minutes
- ✅ OHLC data storage (Open/High/Low/Close)
- ✅ Volume and change tracking

**REST APIs:**
```bash
GET  /api/market-data/stocks              # All stocks with latest prices
GET  /api/market-data/stocks/{symbol}     # Specific stock data
POST /api/market-data/stocks/{symbol}/refresh  # Manual refresh
GET  /api/market-data/stocks/health       # Health check
```

**Response Example:**
```json
{
  "symbol": "INFY",
  "name": "Infosys Limited",
  "currentPrice": 1450.25,
  "dayOpen": 1445.00,
  "dayHigh": 1455.50,
  "dayLow": 1440.00,
  "volume": 5000000,
  "changePercent": 0.36
}
```

---

### 2️⃣ Scoring Engine Service (Port 8002)

**Purpose:** Converts market data into investment recommendations

**Core Modules:**

#### A. Technical Indicator Calculator
Computes market technical signals:
- **RSI (Relative Strength Index)** - Momentum oscillator (0-100)
- **MACD** - Moving average convergence/divergence
- **EMA/SMA** - 12, 26-period EMA, 50 & 200-period SMA
- **Volume Ratio** - Current vs. average volume
- **Volatility** - Standard deviation of returns

#### B. Fundamental Metrics
Analyzes company financials:
- **P/E Ratio** - Price-to-Earnings valuation
- **ROE** - Return on Equity profitability
- **Debt-to-Equity** - Leverage and solvency
- **Revenue Growth** - Expansion potential
- **Profit Margin** - Operating efficiency

#### C. Technical Scoring (0-100)

**Scoring Formula:**
```
Technical Score = 
  RSI Score (30%) + 
  MACD Score (25%) + 
  MA Score (25%) + 
  Volume Score (15%) + 
  Volatility Score (5%)
```

**RSI Scoring Logic:**
- RSI < 30 (Oversold): 50-100 ✅ Bullish
- RSI 30-70 (Neutral): 40-60 🟡 Neutral
- RSI > 70 (Overbought): 0-50 ❌ Bearish

**MACD Scoring Logic:**
- Positive Histogram: 50-100 ✅ Bullish
- Negative Histogram: 0-50 ❌ Bearish

**Moving Average Score:**
- Bullish Alignment (12>26>50>200): High score
- Bearish Alignment (reverse): Low score

**Volume Score:**
- High volume + Price rise: Bullish ✅
- High volume + Price fall: Bearish ❌
- Low volume: Neutral 🟡

#### D. Fundamental Scoring (0-100)

**Scoring Formula:**
```
Fundamental Score = 
  P/E Score (25%) + 
  ROE Score (25%) + 
  D/E Score (20%) + 
  Growth Score (20%) + 
  Margin Score (10%)
```

**P/E Scoring:**
- P/E < 10: Value trap detection (60-100)
- P/E 10-25: Sweet spot (70-85)
- P/E > 50: Overvalued (0-20)

**ROE Scoring:**
- ROE > 30%: Exceptional (90-100)
- ROE 15-30%: Good (70-90)
- ROE < 0%: Distressed (0-20)

**Debt-to-Equity Scoring:**
- D/E < 0.3: Conservative (85-100)
- D/E 0.3-1.0: Healthy (60-85)
- D/E > 2.0: Risky (5-40)

**Growth Scoring:**
- Growth > 30%: Exceptional (90-100)
- Growth 15-30%: Strong (75-90)
- Growth < 0%: Declining (10-40)

#### E. Composite Scoring & Signals

**Final Score Calculation:**
```
Final Score = 
  Technical Score (60%) + 
  Fundamental Score (40%)
```

**Investment Signals:**
| Signal | Score | Meaning |
|--------|-------|---------|
| 🟢 BUY | > 65 | Strong buy - Bullish technicals + fundamentals |
| 🟡 HOLD | 35-65 | Neutral - Wait or accumulate |
| 🔴 SELL | < 35 | Strong sell - Bearish technicals + fundamentals |

**Confidence Score (0-1):**
- Measures alignment between technical and fundamental analysis
- Higher when both agree on direction
- Lower when signals diverge

**Risk Level:**
| Risk | Indicator |
|------|-----------|
| 🟢 LOW | Stable fundamentals + low volatility |
| 🟡 MODERATE | Mixed signals + moderate volatility |
| 🔴 HIGH | Weak fundamentals + high volatility |

**REST APIs:**
```bash
GET  /api/scoring/score/health                   # Health check
POST /api/scoring/score/{symbol}                 # Score stock
GET  /api/scoring/score/{symbol}                 # Get score
GET  /api/scoring/score/top                      # Top 10
GET  /api/scoring/score/ranked                   # Ranked by signal
POST /api/scoring/score/trigger-all              # Manual trigger
```

**Response Example:**
```json
{
  "symbol": "INFY",
  "name": "Infosys Limited",
  "finalScore": 72.5,
  "signal": "BUY",
  "confidence": 0.85,
  "riskLevel": "LOW",
  "technicalScore": 75.0,
  "fundamentalScore": 68.0,
  "currentPrice": 1450.25,
  "timestamp": 1718278800000
}
```

**Ranked Response Example:**
```json
{
  "buyCandidates": [
    { "symbol": "INFY", "finalScore": 72.5, ... },
    { "symbol": "TCS", "finalScore": 68.3, ... }
  ],
  "holdCandidates": [
    { "symbol": "HDFC", "finalScore": 54.2, ... }
  ],
  "sellCandidates": [
    { "symbol": "RELIANCE", "finalScore": 28.5, ... }
  ],
  "generatedAt": 1718278800000
}
```

---

### 3️⃣ Frontend Dashboard (Port 3000)

**Features:**
- Real-time stock data from Market Data Service
- Investment signals from Scoring Engine
- Buy/Hold/Sell recommendations
- Price charts with OHLC display
- Auto-refresh capability

---

### 4️⃣ PostgreSQL Database (Port 5432)

**Tables:**
```sql
stocks          -- Stock metadata
stock_prices    -- OHLC data (5M interval)
stock_scores    -- Scoring results (30M interval)
```

**Indexes:**
- `stock_prices(stock_id, timestamp DESC)` - Fast price lookups
- `stock_scores(final_score DESC)` - Ranking queries
- `stock_scores(signal)` - Filter by recommendation

---

## Quick Start

### Docker (Recommended)

```bash
cd investiq-platform

# Build and start all services
docker-compose up --build

# Wait 30-60 seconds for initialization
# Then access:
# Dashboard:       http://localhost:3000
# Market Data:     http://localhost:8001/api/market-data/stocks
# Scoring:         http://localhost:8002/api/scoring/score/ranked
```

### Test APIs

```bash
# Health checks
curl http://localhost:8001/api/market-data/stocks/health
curl http://localhost:8002/api/scoring/score/health

# Get all stocks
curl http://localhost:8001/api/market-data/stocks

# Score a stock
curl -X POST http://localhost:8002/api/scoring/score/INFY

# Get ranked scores
curl http://localhost:8002/api/scoring/score/ranked
```

### Local Development

```bash
# Market Data Service
cd backend/market-data-service
mvn spring-boot:run

# Scoring Engine Service (new terminal)
cd backend/scoring-engine-service
mvn spring-boot:run

# Frontend (new terminal)
cd frontend
npm install
npm run dev
```

---

## Project Phases

| Phase | Status | Features |
|-------|--------|----------|
| **1** | ✅ Complete | Project scaffold, Docker, DB schema |
| **2** | ✅ Complete | Market data, OHLC, REST APIs, Dashboard |
| **3** | ✅ **COMPLETE** | **Technical scoring, Fundamental scoring, Deterministic logic, Investment signals** |
| **4** | ⏳ Planned | WebSocket, Real-time updates, Portfolio tracking |
| **5** | ⏳ Planned | Kafka, ML models, Advanced analytics, Auth |

---

## Why Deterministic Scoring?

✅ **Transparency**: Every score is explainable  
✅ **Reproducibility**: Same inputs = Same outputs  
✅ **Auditability**: Easy to trace recommendation logic  
✅ **Consistency**: Comparable scores across stocks  
✅ **Stability**: No model drift, no retraining needed  

*Machine learning models can be added in Phase 4 after validating this approach.*

---

## Database Schema

### Stock Prices (OHLC)
```sql
CREATE TABLE stock_prices (
    id SERIAL PRIMARY KEY,
    stock_id INTEGER NOT NULL REFERENCES stocks(id),
    open_price DECIMAL(12,2),
    high_price DECIMAL(12,2),
    low_price DECIMAL(12,2),
    close_price DECIMAL(12,2),
    volume BIGINT,
    change_percent DECIMAL(6,2),
    timestamp TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX(stock_id, timestamp DESC)
);
```

### Stock Scores
```sql
CREATE TABLE stock_scores (
    id SERIAL PRIMARY KEY,
    symbol VARCHAR(20) NOT NULL,
    name VARCHAR(255),
    technical_score DECIMAL(5,2),
    fundamental_score DECIMAL(5,2),
    final_score DECIMAL(5,2),
    signal VARCHAR(10),
    confidence DECIMAL(3,2),
    risk_level VARCHAR(20),
    current_price DECIMAL(12,2),
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    INDEX(final_score DESC),
    INDEX(signal)
);
```

---

## Initial Stocks

| Symbol | Company | Sector |
|--------|---------|--------|
| INFY | Infosys Limited | IT |
| TCS | Tata Consultancy Services | IT |
| RELIANCE | Reliance Industries | Energy |
| HDFC | HDFC Bank | Banking |
| BAJAJ | Bajaj Auto | Automobile |

---

## Configuration

Environment variables in `.env`:
```bash
# Database
POSTGRES_USER=investiq_user
POSTGRES_PASSWORD=investiq_pass
POSTGRES_DB=investiq

# Services
MARKET_DATA_PORT=8001
SCORING_ENGINE_PORT=8002
FRONTEND_PORT=3000

# API URLs
NEXT_PUBLIC_API_URL=http://localhost:8001/api/market-data
```

---

## Performance

| Metric | Target |
|--------|--------|
| Price Refresh Rate | 5 minutes |
| Score Calculation | 30 minutes |
| Score per Stock | < 100ms |
| API Response | < 200ms |
| Storage (1000 records) | ~1MB |

---

## File Structure

```
backend/scoring-engine-service/src/main/java/com/investiq/scoring/
├── calculator/
│   ├── TechnicalIndicatorCalculator.java
│   ├── TechnicalScoreCalculator.java
│   ├── FundamentalScoreCalculator.java
│   └── CompositeScoreCalculator.java
├── client/
│   └── MarketDataServiceClient.java
├── controller/
│   └── ScoringController.java
├── service/
│   └── ScoringService.java
├── repository/
│   └── StockScoreRepository.java
├── entity/
│   └── StockScore.java
├── model/
│   ├── TechnicalIndicators.java
│   └── FundamentalMetrics.java
├── dto/
│   ├── StockScoreResponseDTO.java
│   ├── RankedScoresResponseDTO.java
│   └── StockDataFromMarketServiceDTO.java
└── config/
    └── RestTemplateConfig.java
```

---

## Troubleshooting

**Port conflicts:**
```bash
lsof -i :3000   # Frontend
lsof -i :8001   # Market Data
lsof -i :8002   # Scoring
lsof -i :5432   # Database
```

**Database issues:**
```bash
docker-compose restart postgres
docker-compose logs postgres
```

**Service connectivity:**
```bash
docker-compose logs market-data-service
docker-compose logs scoring-engine-service
```

---

## Next Steps (Phase 4)

- [ ] WebSocket support for real-time streaming
- [ ] Portfolio tracking & alerts
- [ ] Historical score trending
- [ ] ML model integration for enhanced predictions
- [ ] User authentication & multi-account support

---

## License

MIT

## Support

Questions? Check `.github/copilot-instructions.md`
