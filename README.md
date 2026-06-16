# InvestIQ Platform

A full-stack stock analysis and scoring platform with real-time market data integration.

## Architecture

```
investiq-platform/
├── backend/
│   ├── market-data-service/          # Stock data aggregation & REST API (Spring Boot)
│   └── scoring-engine-service/       # Scoring & recommendations (Spring Boot)
├── frontend/                          # Next.js dashboard
├── postgres/                          # Database initialization & schema
└── docker-compose.yml                 # Full system orchestration
```

## Services

### Market Data Service (Port 8001)
- **Real-time OHLC data** fetching and storage
- Simulated Yahoo Finance integration (ready for real API)
- Stock price scheduling (every 5 minutes)
- REST APIs for stock data retrieval

**Endpoints:**
- `GET /api/market-data/stocks` - Get all stocks with latest prices
- `GET /api/market-data/stocks/{symbol}` - Get specific stock data
- `POST /api/market-data/stocks/{symbol}/refresh` - Manually refresh stock price
- `GET /api/market-data/stocks/health` - Service health check

### Scoring Engine Service (Port 8002)
- Technical & fundamental analysis (Phase 3)
- BUY/HOLD/SELL recommendations (Phase 3)
- Endpoints: `/api/scoring/score/*`

### Frontend Dashboard (Port 3000)
- Next.js React application
- Real-time stock recommendations based on API data
- Groww-like UI with OHLC display
- Automatic data refresh capability

### PostgreSQL (Port 5432)
- Centralized database for all services
- OHLC data storage with proper indexing
- Initial schema with mock Indian stocks

## Data Model

### Stock Prices Table (OHLC)
```sql
stock_prices (
  id, stock_id, open_price, high_price, low_price, 
  close_price, volume, change_percent, timestamp, created_at
)
```

Indexes on `(stock_id, timestamp DESC)` for efficient historical queries.

## Getting Started

### Prerequisites
- Docker & Docker Compose
- Java 17+ (for local development)
- Node.js 20+ (for local frontend development)

### Quick Start (Docker)

```bash
# Build and start all services
docker-compose up --build

# Access services
# Dashboard:       http://localhost:3000
# Market Data API: http://localhost:8001/api/market-data/stocks
# Scoring API:     http://localhost:8002/api/scoring/score/health


### Health Checks

```bash
# Check all services
curl http://localhost:8001/api/market-data/stocks/health
curl http://localhost:8002/api/scoring/score/health

# Get all stocks with prices
curl http://localhost:8001/api/market-data/stocks

# Get specific stock
curl http://localhost:8001/api/market-data/stocks/INFY
```

### Local Development

#### Backend - Market Data Service
```bash
cd backend/market-data-service
mvn spring-boot:run
# Available at: http://localhost:8001/api/market-data
```

#### Backend - Scoring Engine Service
```bash
cd backend/scoring-engine-service
mvn spring-boot:run
# Available at: http://localhost:8002/api/scoring
```

#### Frontend
```bash
cd frontend
npm install
npm run dev
# Available at: http://localhost:3000
```

## Project Phases

### ✅ Phase 1: MVP Structure (Complete)
- Project scaffolding
- Docker Compose setup
- Basic Spring Boot services
- Database schema

### ✅ Phase 2: Market Data Integration (Complete)
- Yahoo Finance client (simulated)
- OHLC data ingestion pipeline
- REST APIs for stock data
- Next.js dashboard with real API integration
- Scheduled data refresh (5-minute intervals)

### ⏳ Phase 3: Scoring Engine
- Technical indicators (RSI, MACD, Moving Averages)
- Fundamental ratios (P/E, PEG, etc.)
- ML-based scoring models
- BUY/HOLD/SELL recommendations

### ⏳ Phase 4: Real-Time Updates
- WebSocket support
- Live price streaming
- Portfolio tracking

### ⏳ Phase 5: Advanced Features
- Kafka for event streaming
- Multi-user authentication
- Advanced charting & analytics

## API Response Examples

### Get All Stocks
```bash
curl http://localhost:8001/api/market-data/stocks
```

Response:
```json
[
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
]
```

### Refresh Stock Price
```bash
curl -X POST http://localhost:8001/api/market-data/stocks/INFY/refresh
```

Response:
```json
{
  "status": "refreshed",
  "symbol": "INFY"
}
```

## Database

### Initial Stocks (Mock Data)
- INFY (Infosys Limited) - IT
- TCS (Tata Consultancy Services) - IT
- RELIANCE (Reliance Industries) - Energy
- HDFC (HDFC Bank) - Banking
- BAJAJ (Bajaj Auto) - Automobile

Add more stocks by modifying `postgres/init.sql`.

## Configuration

Environment variables are defined in `.env` and overridden in `docker-compose.yml`.

Key variables:
- `POSTGRES_USER` / `POSTGRES_PASSWORD` / `POSTGRES_DB`
- `SPRING_DATASOURCE_URL` / `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD`
- `NEXT_PUBLIC_API_URL`

## Troubleshooting

### Port Already in Use
```bash
# Change ports in docker-compose.yml if needed
# or kill existing processes:
lsof -i :3000  # Frontend
lsof -i :8001  # Market Data
lsof -i :8002  # Scoring
lsof -i :5432  # PostgreSQL
```

### Database Connection Errors
```bash
# Ensure PostgreSQL is healthy
docker-compose ps
docker-compose logs postgres

# Restart services
docker-compose restart
```

### Frontend API Connection Issues
```bash
# Verify API URL in .env.local
cat frontend/.env.local

# Check backend is running
curl http://localhost:8001/api/market-data/stocks/health
```

## Performance Notes

- **Data Refresh Rate**: Every 5 minutes (configurable in MarketDataService.java)
- **Database Indexes**: Optimized for time-series queries
- **API Response Time**: < 100ms for recent price queries
- **Storage**: ~1MB per 1000 price records

## Future Enhancements

- Real Yahoo Finance / Alpha Vantage API integration
- Machine learning models for prediction
- WebSocket for real-time updates
- Cache layer (Redis) for frequently accessed data
- Kafka for event streaming
- Advanced charting with TradingView charts

## License

MIT

## Support

For issues or questions, please refer to `.github/copilot-instructions.md`.

