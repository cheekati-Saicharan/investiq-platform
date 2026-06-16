import React, { useEffect, useState } from 'react';
import apiClient, { Portfolio, StockScore } from '../lib/apiClient';
import { useWebSocket } from '../lib/useWebSocket';

interface ScoreUpdate {
  symbol: string;
  score: number;
  signal: string;
  change?: number;
  technicalScore: number;
  fundamentalScore: number;
  confidence: number;
  riskLevel: string;
  currentPrice: number;
}

const DEMO_USER_ID = 'demo-user';

const toNumber = (value: number | null | undefined): number =>
  typeof value === 'number' && Number.isFinite(value) ? value : 0;

const formatNumber = (value: number | null | undefined, digits = 2): string =>
  toNumber(value).toFixed(digits);

const getSignalColor = (signal: string | null | undefined): string => {
  if (signal === 'BUY') return 'green';
  if (signal === 'SELL') return 'red';
  return 'orange';
};

export default function Dashboard() {
  const [scores, setScores] = useState<StockScore[]>([]);
  const [portfolios, setPortfolios] = useState<Portfolio[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [portfolioError, setPortfolioError] = useState<string | null>(null);
  const [lastUpdated, setLastUpdated] = useState<Date | null>(null);
  const { connected, error: wsError, subscribe, unsubscribe } = useWebSocket();

  useEffect(() => {
    loadDashboard();
  }, []);

  useEffect(() => {
    if (!connected) {
      return;
    }

    const subscription = subscribe('/topic/scores/all', (update: ScoreUpdate) => {
      setScores(previousScores => mergeScoreUpdate(previousScores, update));
      setLastUpdated(new Date());
    });

    return () => {
      if (subscription) {
        unsubscribe('/topic/scores/all');
      }
    };
  }, [connected]);

  const mergeScoreUpdate = (currentScores: StockScore[], update: ScoreUpdate): StockScore[] => {
    if (!update?.symbol) {
      return currentScores;
    }

    const existing = currentScores.find(score => score.symbol === update.symbol);
    const nextScore: StockScore = {
      symbol: update.symbol,
      name: existing?.name || update.symbol,
      finalScore: toNumber(update.score),
      signal: update.signal || existing?.signal || 'HOLD',
      confidence: toNumber(update.confidence),
      riskLevel: update.riskLevel || existing?.riskLevel || 'MODERATE',
      technicalScore: toNumber(update.technicalScore),
      fundamentalScore: toNumber(update.fundamentalScore),
      currentPrice: toNumber(update.currentPrice),
      timestamp: Date.now(),
    };

    return [
      nextScore,
      ...currentScores.filter(score => score.symbol !== update.symbol),
    ]
      .sort((a, b) => toNumber(b.finalScore) - toNumber(a.finalScore))
      .slice(0, 10);
  };

  const loadDashboard = async () => {
    try {
      setLoading(true);
      setError(null);
      setPortfolioError(null);

      const [topScores, userPortfolios] = await Promise.all([
        apiClient.getTopScores(),
        apiClient.getUserPortfolios(DEMO_USER_ID).catch(err => {
          setPortfolioError(err instanceof Error ? err.message : 'Failed to load portfolio data');
          return [];
        }),
      ]);

      setScores(Array.isArray(topScores) ? topScores : []);
      setPortfolios(Array.isArray(userPortfolios) ? userPortfolios : []);
      setLastUpdated(new Date());
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load dashboard data');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div style={{ padding: '20px', fontFamily: 'system-ui' }}>
        <h1>InvestIQ Dashboard</h1>
        <p>Loading live scores...</p>
      </div>
    );
  }

  return (
    <div style={{ padding: '20px', fontFamily: 'system-ui' }}>
      <h1>InvestIQ Dashboard</h1>

      {error && (
        <div style={{ color: 'red', marginBottom: '16px' }}>
          {error}
        </div>
      )}

      <div style={{ marginBottom: '20px', display: 'flex', gap: '12px', alignItems: 'center' }}>
        <button
          onClick={loadDashboard}
          style={{
            padding: '10px 20px',
            backgroundColor: '#007bff',
            color: 'white',
            border: 'none',
            borderRadius: '5px',
            cursor: 'pointer',
          }}
        >
          Refresh
        </button>
        <span style={{ color: connected ? 'green' : '#666', fontSize: '14px' }}>
          WebSocket: {connected ? 'connected' : 'offline'}
        </span>
        {wsError && <span style={{ color: '#b45309', fontSize: '14px' }}>{wsError}</span>}
      </div>

      <div style={{ marginBottom: '28px' }}>
        <h2>Live Scoring Engine</h2>

        {scores.length === 0 ? (
          <p>No scores available yet. Use Refresh after the backend services finish startup.</p>
        ) : (
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr style={{ backgroundColor: '#f0f0f0' }}>
                <th style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'left' }}>Symbol</th>
                <th style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'left' }}>Name</th>
                <th style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'right' }}>Price</th>
                <th style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'right' }}>Technical</th>
                <th style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'right' }}>Fundamental</th>
                <th style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'right' }}>Final Score</th>
                <th style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'left' }}>Signal</th>
                <th style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'right' }}>Confidence</th>
                <th style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'left' }}>Risk</th>
              </tr>
            </thead>
            <tbody>
              {scores.map(score => (
                <tr key={score.symbol}>
                  <td style={{ border: '1px solid #ddd', padding: '10px', fontWeight: 'bold' }}>
                    {score.symbol}
                  </td>
                  <td style={{ border: '1px solid #ddd', padding: '10px' }}>
                    {score.name || score.symbol}
                  </td>
                  <td style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'right' }}>
                    Rs {formatNumber(score.currentPrice)}
                  </td>
                  <td style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'right' }}>
                    {formatNumber(score.technicalScore, 1)}
                  </td>
                  <td style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'right' }}>
                    {formatNumber(score.fundamentalScore, 1)}
                  </td>
                  <td style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'right', fontWeight: 'bold' }}>
                    {formatNumber(score.finalScore, 1)}
                  </td>
                  <td
                    style={{
                      border: '1px solid #ddd',
                      padding: '10px',
                      color: getSignalColor(score.signal),
                      fontWeight: 'bold',
                    }}
                  >
                    {score.signal || 'HOLD'}
                  </td>
                  <td style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'right' }}>
                    {formatNumber(toNumber(score.confidence) * 100, 0)}%
                  </td>
                  <td style={{ border: '1px solid #ddd', padding: '10px' }}>
                    {score.riskLevel || 'MODERATE'}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      <div style={{ marginBottom: '20px' }}>
        <h2>Portfolio Summary</h2>
        {portfolioError && <p style={{ color: '#b45309' }}>{portfolioError}</p>}
        {portfolios.length === 0 ? (
          <p>No portfolios found for {DEMO_USER_ID}.</p>
        ) : (
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr style={{ backgroundColor: '#f0f0f0' }}>
                <th style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'left' }}>Name</th>
                <th style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'right' }}>Total Value</th>
                <th style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'right' }}>Cash</th>
                <th style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'right' }}>Gain %</th>
              </tr>
            </thead>
            <tbody>
              {portfolios.map(portfolio => (
                <tr key={portfolio.id}>
                  <td style={{ border: '1px solid #ddd', padding: '10px', fontWeight: 'bold' }}>
                    {portfolio.name || `Portfolio ${portfolio.id}`}
                  </td>
                  <td style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'right' }}>
                    Rs {formatNumber(portfolio.totalValue)}
                  </td>
                  <td style={{ border: '1px solid #ddd', padding: '10px', textAlign: 'right' }}>
                    Rs {formatNumber(portfolio.cashBalance)}
                  </td>
                  <td
                    style={{
                      border: '1px solid #ddd',
                      padding: '10px',
                      textAlign: 'right',
                      color: toNumber(portfolio.gainPercent) >= 0 ? 'green' : 'red',
                      fontWeight: 'bold',
                    }}
                  >
                    {formatNumber(portfolio.gainPercent)}%
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      <div style={{ marginTop: '20px', fontSize: '12px', color: '#666' }}>
        <p>Last updated: {lastUpdated ? lastUpdated.toLocaleString() : 'Not available'}</p>
      </div>

      <div style={{ marginTop: '20px', display: 'flex', gap: '10px' }}>
        <a href="/" style={{
          display: 'inline-block',
          padding: '10px 20px',
          backgroundColor: '#6c757d',
          color: 'white',
          textDecoration: 'none',
          borderRadius: '5px',
        }}>
          Back to Home
        </a>
        <a href="/portfolio" style={{
          display: 'inline-block',
          padding: '10px 20px',
          backgroundColor: '#198754',
          color: 'white',
          textDecoration: 'none',
          borderRadius: '5px',
        }}>
          Manage Portfolio
        </a>
      </div>
    </div>
  );
}
