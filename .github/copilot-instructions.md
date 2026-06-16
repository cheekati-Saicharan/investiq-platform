# InvestIQ Platform Development Guidelines

## Project Structure

This is an MVP (Minimum Viable Product) for a full-stack stock analysis platform with:
- **Spring Boot Microservices**: Market data aggregation & scoring engine
- **Next.js Frontend**: React dashboard
- **PostgreSQL**: Centralized database
- **Docker Compose**: Local development & deployment

## Development Workflow

### Backend Development
1. Market Data Service (Port 8001): Stock data retrieval & caching
2. Scoring Engine Service (Port 8002): Technical/fundamental analysis & recommendations

### Frontend Development
- Next.js dashboard (Port 3000): Display stock data and recommendations

### Database
- PostgreSQL (Port 5432): Stores stocks, prices, scores, and analytics

## Current Phase: MVP
- ✅ Project structure
- ✅ Database schema
- ✅ Basic REST endpoints
- ⏳ Yahoo Finance integration
- ⏳ Scoring algorithms
- ⏳ Real-time updates

## Future Phases
- Phase 2: Real market data APIs
- Phase 3: ML-based scoring & predictions
- Phase 4: Kafka for event streaming
- Phase 5: Advanced analytics & dashboards

## Key Features to Implement

1. **Market Data Service**
   - [ ] Yahoo Finance API client
   - [ ] Mock data fallback
   - [ ] Stock price caching

2. **Scoring Engine**
   - [ ] Technical indicators (RSI, MACD, Moving Averages)
   - [ ] Fundamental ratios (P/E, PEG, etc.)
   - [ ] Recommendation algorithm

3. **Frontend**
   - [ ] Stock search & discovery
   - [ ] Portfolio tracking
   - [ ] Real-time price updates
   - [ ] Recommendation display

## Testing & Validation

```bash
# Health checks
curl http://localhost:8001/api/market-data/stocks/health
curl http://localhost:8002/api/scoring/score/health
```

## Deployment

Run with Docker Compose:
```bash
docker-compose up --build
```

Access:
- Dashboard: http://localhost:3000
- Market Data API: http://localhost:8001/api/market-data
- Scoring API: http://localhost:8002/api/scoring
- PostgreSQL: localhost:5432

## Notes

- All services auto-connect through Docker networks
- Database initialization runs automatically on first startup
- Mock data provides baseline for testing
