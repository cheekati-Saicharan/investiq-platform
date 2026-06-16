import { useState, useEffect } from 'react';
import apiClient, { ScoreHistory, StockData } from '@/lib/apiClient';
import styles from '@/styles/History.module.css';

const toNumber = (value: number | null | undefined): number =>
  typeof value === 'number' && Number.isFinite(value) ? value : 0;

const clampPercent = (value: number | null | undefined): number =>
  Math.max(0, Math.min(100, toNumber(value)));

export default function HistoryPage() {
  const [symbol, setSymbol] = useState('');
  const [days, setDays] = useState(30);
  const [stocks, setStocks] = useState<StockData[]>([]);
  const [history, setHistory] = useState<ScoreHistory[]>([]);
  const [loading, setLoading] = useState(false);
  const [stockLoading, setStockLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    loadStocks();
  }, []);

  useEffect(() => {
    if (symbol) {
      loadHistory();
    }
  }, [symbol, days]);

  const loadStocks = async () => {
    setStockLoading(true);
    setError(null);
    try {
      const data = await apiClient.getAllStocks();
      const stockList = Array.isArray(data) ? data : [];
      setStocks(stockList);
      if (!symbol && stockList.length > 0) {
        setSymbol(stockList[0].symbol);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load stock list');
    } finally {
      setStockLoading(false);
    }
  };

  const loadHistory = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await apiClient.getScoreTrend(symbol, days);
      setHistory(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load history');
    } finally {
      setLoading(false);
    }
  };

  const stats = history.length > 0 ? {
    avgFinalScore: (history.reduce((sum, h) => sum + toNumber(h.finalScore), 0) / history.length).toFixed(2),
    maxScore: Math.max(...history.map(h => toNumber(h.finalScore))).toFixed(2),
    minScore: Math.min(...history.map(h => toNumber(h.finalScore))).toFixed(2),
    latestSignal: history[0]?.signal || 'N/A',
  } : null;

  return (
    <div className={styles.container}>
      <h1>Score History & Trends</h1>

      <div className={styles.section}>
        <h2>Filters</h2>
        <div className={styles.filterRow}>
          <div className={styles.filterGroup}>
            <label>Stock</label>
            <select
              value={symbol}
              onChange={event => setSymbol(event.target.value)}
              className={styles.select}
              disabled={stockLoading || stocks.length === 0}
            >
              {stocks.map(stock => (
                <option key={stock.symbol} value={stock.symbol}>
                  {stock.symbol}
                </option>
              ))}
            </select>
          </div>

          <div className={styles.filterGroup}>
            <label>Days</label>
            <select
              value={days}
              onChange={event => setDays(parseInt(event.target.value, 10))}
              className={styles.select}
            >
              <option value={7}>Last 7 days</option>
              <option value={14}>Last 14 days</option>
              <option value={30}>Last 30 days</option>
              <option value={60}>Last 60 days</option>
              <option value={90}>Last 90 days</option>
            </select>
          </div>
        </div>
      </div>

      {stats && (
        <div className={styles.section}>
          <h2>Statistics</h2>
          <div className={styles.statsGrid}>
            <div className={styles.statBox}>
              <div className={styles.statLabel}>Average Score</div>
              <div className={styles.statValue}>{stats.avgFinalScore}</div>
            </div>

            <div className={styles.statBox}>
              <div className={styles.statLabel}>Highest Score</div>
              <div className={styles.statValue}>{stats.maxScore}</div>
            </div>

            <div className={styles.statBox}>
              <div className={styles.statLabel}>Lowest Score</div>
              <div className={styles.statValue}>{stats.minScore}</div>
            </div>

            <div className={styles.statBox}>
              <div className={styles.statLabel}>Latest Signal</div>
              <div className={`${styles.statValue} ${styles[stats.latestSignal.toLowerCase()] || ''}`}>
                {stats.latestSignal}
              </div>
            </div>
          </div>
        </div>
      )}

      <div className={styles.section}>
        <h2>Score Timeline</h2>

        {error && <div className={styles.error}>{error}</div>}
        {(loading || stockLoading) && <div className={styles.loading}>Loading...</div>}

        {history.length > 0 ? (
          <div className={styles.historyTable}>
            <table>
              <thead>
                <tr>
                  <th>Date</th>
                  <th>Technical Score</th>
                  <th>Fundamental Score</th>
                  <th>Final Score</th>
                  <th>Signal</th>
                  <th>Confidence</th>
                </tr>
              </thead>
              <tbody>
                {history.map((record, idx) => {
                  const signal = record.signal || 'HOLD';
                  const technicalScore = clampPercent(record.technicalScore);
                  const fundamentalScore = clampPercent(record.fundamentalScore);
                  const finalScore = clampPercent(record.finalScore);

                  return (
                    <tr key={`${record.symbol}-${record.date}-${idx}`}>
                      <td>{record.date ? new Date(record.date).toLocaleDateString() : 'N/A'}</td>
                      <td>
                        <div className={styles.scoreBar}>
                          <div
                            className={styles.scoreValue}
                            style={{
                              width: `${technicalScore}%`,
                              backgroundColor: `hsl(${technicalScore * 1.2}, 100%, 40%)`,
                            }}
                          >
                            {technicalScore.toFixed(1)}
                          </div>
                        </div>
                      </td>
                      <td>
                        <div className={styles.scoreBar}>
                          <div
                            className={styles.scoreValue}
                            style={{
                              width: `${fundamentalScore}%`,
                              backgroundColor: `hsl(${fundamentalScore * 1.2}, 100%, 40%)`,
                            }}
                          >
                            {fundamentalScore.toFixed(1)}
                          </div>
                        </div>
                      </td>
                      <td>
                        <div className={styles.scoreBar}>
                          <div
                            className={styles.scoreValue}
                            style={{
                              width: `${finalScore}%`,
                              backgroundColor: `hsl(${finalScore * 1.2}, 100%, 40%)`,
                            }}
                          >
                            {finalScore.toFixed(1)}
                          </div>
                        </div>
                      </td>
                      <td>
                        <span className={`${styles.signal} ${styles[signal.toLowerCase()] || ''}`}>
                          {signal}
                        </span>
                      </td>
                      <td>{(toNumber(record.confidence) * 100).toFixed(0)}%</td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        ) : (
          !loading && !stockLoading && <div className={styles.empty}>No history data available</div>
        )}
      </div>
    </div>
  );
}
