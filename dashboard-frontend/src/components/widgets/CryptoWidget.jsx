import React from 'react';
import { BiBitcoin } from 'react-icons/bi';

const CryptoWidget = ({ data }) => {
  if (!data || !data.prices) return null;

  // Format currency
  const formatCurrency = (value) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD'
    }).format(value);
  };

  return (
    <div className="glass-panel">
      <div className="widget-header">
        <BiBitcoin className="widget-icon" />
        <h2>Markets</h2>
        {data.status && (
          <span className={`status-badge status-${data.status}`}>
            {data.status === 'live' ? '🟢 Live' : '🟠 Cached Data'}
          </span>
        )}
      </div>
      
      <div className="crypto-list">
        {Object.entries(data.prices).map(([coin, values]) => {
            // Usually returns like { bitcoin: { usd: 65000 }, ethereum: { usd: 3500 } }
            // Some error responses might return { error: { usd: 0 } }
            const price = values.usd || 0;
            return (
              <div key={coin} className="crypto-item">
                <div className="crypto-name">{coin}</div>
                <div className="crypto-price">{formatCurrency(price)}</div>
              </div>
            );
        })}
      </div>
    </div>
  );
};

export default CryptoWidget;
