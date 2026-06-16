import axios, { AxiosInstance } from 'axios';

interface StockData {
  symbol: string;
  name: string;
  currentPrice: number;
  dayOpen: number;
  dayHigh: number;
  dayLow: number;
  volume: number;
  changePercent: number;
  marketCap?: number;
  pe?: number;
}

interface ScoreHistory {
  symbol: string;
  date: string;
  technicalScore: number;
  fundamentalScore: number;
  finalScore: number;
  signal: string;
  confidence: number;
}

interface StockScore {
  symbol: string;
  name: string;
  finalScore: number;
  signal: string;
  confidence: number;
  riskLevel: string;
  technicalScore: number;
  fundamentalScore: number;
  currentPrice: number;
  timestamp?: number;
}

interface Portfolio {
  id: number;
  userId: string;
  name: string;
  totalValue: number;
  cashBalance: number;
  holdings: PortfolioHolding[];
  totalGain: number;
  gainPercent: number;
}

interface PortfolioHolding {
  symbol: string;
  quantity: number;
  averageCost: number;
  currentPrice: number;
  totalCost: number;
  currentValue: number;
  gain: number;
  gainPercent: number;
}

interface PortfolioPNL {
  portfolioId: number;
  portfolioName: string;
  totalInvested: number;
  currentValue: number;
  totalGain: number;
  gainPercent: number;
  cashBalance: number;
  holdingPNLs: Array<{
    symbol: string;
    quantity: number;
    averageCost: number;
    currentPrice: number;
    gain: number;
    gainPercent: number;
  }>;
}

class ApiClient {
  private marketClient: AxiosInstance;
  private scoringClient: AxiosInstance;

  constructor() {
    const marketBaseURL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8001/api/market-data';
    const scoringBaseURL = process.env.NEXT_PUBLIC_SCORING_API_URL || 'http://localhost:8002/api';
    
    this.marketClient = axios.create({
      baseURL: marketBaseURL,
      timeout: 10000,
    });

    this.scoringClient = axios.create({
      baseURL: scoringBaseURL,
      timeout: 10000,
    });
  }

  // ============ Market Data APIs ============

  async getAllStocks(): Promise<StockData[]> {
    try {
      const response = await this.marketClient.get('/stocks');
      return response.data;
    } catch (error) {
      console.error('Error fetching all stocks:', error);
      throw error;
    }
  }

  async getStockData(symbol: string): Promise<StockData> {
    try {
      const response = await this.marketClient.get(`/stocks/${symbol}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching stock data for ${symbol}:`, error);
      throw error;
    }
  }

  async refreshStockPrice(symbol: string): Promise<void> {
    try {
      await this.marketClient.post(`/stocks/${symbol}/refresh`);
    } catch (error) {
      console.error(`Error refreshing stock price for ${symbol}:`, error);
      throw error;
    }
  }

  // ============ History APIs ============

  async getTopScores(): Promise<StockScore[]> {
    try {
      const response = await this.scoringClient.get('/scores/top');
      return response.data;
    } catch (error) {
      console.error('Error fetching top scores:', error);
      throw error;
    }
  }

  async getScore(symbol: string): Promise<StockScore> {
    try {
      const response = await this.scoringClient.get(`/scores/${symbol}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching score for ${symbol}:`, error);
      throw error;
    }
  }

  async triggerAllScoring(): Promise<void> {
    try {
      await this.scoringClient.post('/scores/trigger-all');
    } catch (error) {
      console.error('Error triggering scoring:', error);
      throw error;
    }
  }

  async getScoreHistory(symbol: string): Promise<ScoreHistory[]> {
    try {
      const response = await this.scoringClient.get(`/scores/history/${symbol}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching score history for ${symbol}:`, error);
      throw error;
    }
  }

  async getScoreTrend(symbol: string, days: number = 30): Promise<ScoreHistory[]> {
    try {
      const response = await this.scoringClient.get(`/scores/${symbol}/trend`, {
        params: { days },
      });
      return response.data;
    } catch (error) {
      console.error(`Error fetching score trend for ${symbol}:`, error);
      throw error;
    }
  }

  async getScoresForDate(date: string): Promise<ScoreHistory[]> {
    try {
      const response = await this.scoringClient.get(`/scores/date/${date}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching scores for date ${date}:`, error);
      throw error;
    }
  }

  // ============ Portfolio APIs ============

  async createPortfolio(userId: string, name: string, initialCash: number = 100000): Promise<Portfolio> {
    try {
      const response = await this.scoringClient.post(`/portfolio`, null, {
        params: { userId, name, initialCash: initialCash.toString() },
      });
      return response.data;
    } catch (error) {
      console.error('Error creating portfolio:', error);
      throw error;
    }
  }

  async getPortfolio(portfolioId: number): Promise<Portfolio> {
    try {
      const response = await this.scoringClient.get(`/portfolio/${portfolioId}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching portfolio ${portfolioId}:`, error);
      throw error;
    }
  }

  async getUserPortfolios(userId: string): Promise<Portfolio[]> {
    try {
      const response = await this.scoringClient.get(`/portfolio/user/${userId}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching portfolios for user ${userId}:`, error);
      throw error;
    }
  }

  async buyStock(portfolioId: number, symbol: string, quantity: number, price: number): Promise<Portfolio> {
    try {
      const response = await this.scoringClient.post(`/portfolio/buy`, {
        portfolioId,
        symbol,
        quantity,
        price: price.toString(),
      });
      return response.data;
    } catch (error) {
      console.error('Error buying stock:', error);
      throw error;
    }
  }

  async sellStock(portfolioId: number, symbol: string, quantity: number, price: number): Promise<Portfolio> {
    try {
      const response = await this.scoringClient.post(`/portfolio/sell`, {
        portfolioId,
        symbol,
        quantity,
        price: price.toString(),
      });
      return response.data;
    } catch (error) {
      console.error('Error selling stock:', error);
      throw error;
    }
  }

  async getPortfolioPNL(portfolioId: number): Promise<PortfolioPNL> {
    try {
      const response = await this.scoringClient.get(`/portfolio/${portfolioId}/pnl`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching P&L for portfolio ${portfolioId}:`, error);
      throw error;
    }
  }

  async getPortfolioTransactions(portfolioId: number) {
    try {
      const response = await this.scoringClient.get(`/portfolio/${portfolioId}/transactions`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching transactions for portfolio ${portfolioId}:`, error);
      throw error;
    }
  }
}

export default new ApiClient();
export type { StockData, StockScore, ScoreHistory, Portfolio, PortfolioHolding, PortfolioPNL };
