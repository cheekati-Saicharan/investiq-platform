import { useState, useEffect } from 'react';
import apiClient, { Portfolio, PortfolioPNL } from '@/lib/apiClient';
import styles from '@/styles/Portfolio.module.css';

const DEMO_USER_ID = 'demo-user';

const toNumber = (value: number | null | undefined): number =>
  typeof value === 'number' && Number.isFinite(value) ? value : 0;

const formatCurrency = (value: number | null | undefined): string =>
  `Rs ${toNumber(value).toFixed(2)}`;

export default function PortfolioPage() {
  const [portfolios, setPortfolios] = useState<Portfolio[]>([]);
  const [selectedPortfolioId, setSelectedPortfolioId] = useState<number | null>(null);
  const [pnl, setPnl] = useState<PortfolioPNL | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [userId] = useState(DEMO_USER_ID);

  const [showCreateForm, setShowCreateForm] = useState(false);
  const [portfolioName, setPortfolioName] = useState('');
  const [showTradeForm, setShowTradeForm] = useState(false);
  const [tradeSymbol, setTradeSymbol] = useState('');
  const [tradeQuantity, setTradeQuantity] = useState('10');
  const [tradePrice, setTradePrice] = useState('1450');
  const [tradeType, setTradeType] = useState<'buy' | 'sell'>('buy');

  useEffect(() => {
    loadPortfolios();
  }, []);

  useEffect(() => {
    if (selectedPortfolioId) {
      loadPortfolioPNL(selectedPortfolioId);
    } else {
      setPnl(null);
    }
  }, [selectedPortfolioId]);

  const loadPortfolios = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await apiClient.getUserPortfolios(userId);
      const portfolioList = Array.isArray(data) ? data : [];
      setPortfolios(portfolioList);
      if (portfolioList.length > 0 && !selectedPortfolioId) {
        setSelectedPortfolioId(portfolioList[0].id);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load portfolios');
    } finally {
      setLoading(false);
    }
  };

  const loadPortfolioPNL = async (portfolioId: number) => {
    try {
      const data = await apiClient.getPortfolioPNL(portfolioId);
      setPnl(data);
    } catch (err) {
      setPnl(null);
      setError(err instanceof Error ? err.message : 'Failed to load portfolio P&L');
    }
  };

  const handleCreatePortfolio = async () => {
    if (!portfolioName.trim()) {
      setError('Please enter portfolio name');
      return;
    }

    setLoading(true);
    setError(null);
    try {
      await apiClient.createPortfolio(userId, portfolioName.trim(), 100000);
      setPortfolioName('');
      setShowCreateForm(false);
      await loadPortfolios();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to create portfolio');
    } finally {
      setLoading(false);
    }
  };

  const handleTrade = async () => {
    const quantity = parseInt(tradeQuantity, 10);
    const price = parseFloat(tradePrice);

    if (!selectedPortfolioId || !tradeSymbol || !Number.isFinite(quantity) || !Number.isFinite(price)) {
      setError('Please fill all trade details');
      return;
    }

    if (quantity <= 0 || price <= 0) {
      setError('Quantity and price must be greater than zero');
      return;
    }

    setLoading(true);
    setError(null);
    try {
      if (tradeType === 'buy') {
        await apiClient.buyStock(selectedPortfolioId, tradeSymbol, quantity, price);
      } else {
        await apiClient.sellStock(selectedPortfolioId, tradeSymbol, quantity, price);
      }

      setTradeSymbol('');
      setTradeQuantity('10');
      setTradePrice('1450');
      setShowTradeForm(false);

      await loadPortfolios();
      await loadPortfolioPNL(selectedPortfolioId);
    } catch (err) {
      setError(err instanceof Error ? err.message : `Failed to ${tradeType} stock`);
    } finally {
      setLoading(false);
    }
  };

  const selectedPortfolio = portfolios.find(portfolio => portfolio.id === selectedPortfolioId);
  const holdingPNLs = pnl?.holdingPNLs ?? [];

  return (
    <div className={styles.container}>
      <h1>Portfolio Manager</h1>

      {error && <div className={styles.error}>{error}</div>}

      <div className={styles.section}>
        <h2>My Portfolios</h2>
        <button
          className={styles.primaryButton}
          onClick={() => setShowCreateForm(!showCreateForm)}
        >
          {showCreateForm ? 'Cancel' : 'Create Portfolio'}
        </button>

        {showCreateForm && (
          <div className={styles.form}>
            <input
              type="text"
              placeholder="Portfolio Name"
              value={portfolioName}
              onChange={event => setPortfolioName(event.target.value)}
              className={styles.input}
            />
            <button
              className={styles.primaryButton}
              onClick={handleCreatePortfolio}
              disabled={loading}
            >
              Create
            </button>
          </div>
        )}

        <div className={styles.portfolioList}>
          {portfolios.length === 0 && !loading ? (
            <div className={styles.empty}>No portfolios found.</div>
          ) : (
            portfolios.map(portfolio => (
              <button
                key={portfolio.id}
                type="button"
                className={`${styles.portfolioCard} ${
                  selectedPortfolioId === portfolio.id ? styles.selected : ''
                }`}
                onClick={() => setSelectedPortfolioId(portfolio.id)}
              >
                <div className={styles.portfolioName}>{portfolio.name || `Portfolio ${portfolio.id}`}</div>
                <div className={styles.portfolioValue}>{formatCurrency(portfolio.totalValue)}</div>
                <div
                  className={`${styles.portfolioGain} ${
                    toNumber(portfolio.gainPercent) >= 0 ? styles.positive : styles.negative
                  }`}
                >
                  {toNumber(portfolio.gainPercent) >= 0 ? '+' : ''}
                  {toNumber(portfolio.gainPercent).toFixed(2)}%
                </div>
              </button>
            ))
          )}
        </div>
      </div>

      {selectedPortfolio && pnl && (
        <>
          <div className={styles.section}>
            <h2>Portfolio Overview: {selectedPortfolio.name}</h2>

            <div className={styles.statsGrid}>
              <div className={styles.statBox}>
                <div className={styles.statLabel}>Total Value</div>
                <div className={styles.statValue}>{formatCurrency(pnl.currentValue)}</div>
              </div>

              <div className={styles.statBox}>
                <div className={styles.statLabel}>Total Invested</div>
                <div className={styles.statValue}>{formatCurrency(pnl.totalInvested)}</div>
              </div>

              <div className={`${styles.statBox} ${toNumber(pnl.gainPercent) >= 0 ? styles.positive : styles.negative}`}>
                <div className={styles.statLabel}>Total Gain</div>
                <div className={styles.statValue}>
                  {formatCurrency(pnl.totalGain)} ({toNumber(pnl.gainPercent).toFixed(2)}%)
                </div>
              </div>

              <div className={styles.statBox}>
                <div className={styles.statLabel}>Cash Balance</div>
                <div className={styles.statValue}>{formatCurrency(pnl.cashBalance)}</div>
              </div>
            </div>
          </div>

          <div className={styles.section}>
            <div className={styles.sectionHeader}>
              <h2>Holdings</h2>
              <button
                className={styles.primaryButton}
                onClick={() => setShowTradeForm(!showTradeForm)}
              >
                {showTradeForm ? 'Cancel' : 'Trade'}
              </button>
            </div>

            {showTradeForm && (
              <div className={styles.form}>
                <select
                  value={tradeType}
                  onChange={event => setTradeType(event.target.value as 'buy' | 'sell')}
                  className={styles.input}
                >
                  <option value="buy">Buy</option>
                  <option value="sell">Sell</option>
                </select>

                <input
                  type="text"
                  placeholder="Symbol (e.g., INFY)"
                  value={tradeSymbol}
                  onChange={event => setTradeSymbol(event.target.value.toUpperCase())}
                  className={styles.input}
                />

                <input
                  type="number"
                  placeholder="Quantity"
                  value={tradeQuantity}
                  onChange={event => setTradeQuantity(event.target.value)}
                  className={styles.input}
                />

                <input
                  type="number"
                  placeholder="Price"
                  step="0.01"
                  value={tradePrice}
                  onChange={event => setTradePrice(event.target.value)}
                  className={styles.input}
                />

                <button
                  className={`${styles.primaryButton} ${tradeType === 'buy' ? styles.buyButton : styles.sellButton}`}
                  onClick={handleTrade}
                  disabled={loading}
                >
                  {tradeType === 'buy' ? 'Buy' : 'Sell'}
                </button>
              </div>
            )}

            <div className={styles.holdingsTable}>
              <table>
                <thead>
                  <tr>
                    <th>Symbol</th>
                    <th>Qty</th>
                    <th>Avg Cost</th>
                    <th>Current Price</th>
                    <th>Total Cost</th>
                    <th>Current Value</th>
                    <th>Gain/Loss</th>
                    <th>Gain %</th>
                  </tr>
                </thead>
                <tbody>
                  {holdingPNLs.length === 0 ? (
                    <tr>
                      <td colSpan={8} className={styles.empty}>No holdings yet.</td>
                    </tr>
                  ) : (
                    holdingPNLs.map(holding => (
                      <tr key={holding.symbol}>
                        <td className={styles.symbol}>{holding.symbol}</td>
                        <td>{toNumber(holding.quantity)}</td>
                        <td>{formatCurrency(holding.averageCost)}</td>
                        <td>{formatCurrency(holding.currentPrice)}</td>
                        <td>{formatCurrency(toNumber(holding.averageCost) * toNumber(holding.quantity))}</td>
                        <td>{formatCurrency(toNumber(holding.currentPrice) * toNumber(holding.quantity))}</td>
                        <td className={toNumber(holding.gain) >= 0 ? styles.positive : styles.negative}>
                          {formatCurrency(holding.gain)}
                        </td>
                        <td className={toNumber(holding.gainPercent) >= 0 ? styles.positive : styles.negative}>
                          {toNumber(holding.gainPercent).toFixed(2)}%
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </>
      )}

      {loading && <div className={styles.loading}>Loading...</div>}
    </div>
  );
}
