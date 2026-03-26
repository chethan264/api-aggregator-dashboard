import React, { useState, useEffect } from 'react';
import axios from 'axios';
import WeatherWidget from './widgets/WeatherWidget';
import NewsWidget from './widgets/NewsWidget';
import CryptoWidget from './widgets/CryptoWidget';
import { BiRefresh } from 'react-icons/bi';

const Dashboard = () => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  const fetchDashboardData = async () => {
    setLoading(true);
    try {
      // Points to Spring Boot backend
      const response = await axios.get('http://localhost:8080/api/v1/dashboard', {
        params: {
          city: 'London',
          newsCountry: 'us',
          newsCategory: 'technology',
          cryptoIds: 'bitcoin,ethereum,solana',
          cryptoCurrencies: 'usd'
        }
      });
      setData(response.data);
    } catch (err) {
      // Log errors internally rather than exposing to the UI
      console.error("Aggregation API failed silently. Maintaining last known UI state. Details:", err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDashboardData();
    // Auto-refresh every 5 minutes
    const interval = setInterval(fetchDashboardData, 5 * 60 * 1000);
    return () => clearInterval(interval);
  }, []);

  return (
    <div className="dashboard-container">
      <header className="dashboard-header">
        <div>
          <h1>SyncHub Overview</h1>
          {data?.lastUpdated && (
            <div style={{ display: 'flex', gap: '16px', color: 'var(--text-secondary)', fontSize: '0.9rem', marginTop: '4px' }}>
              <span>Last updated: {new Date(data.lastUpdated).toLocaleTimeString()}</span>
              <span>•</span>
              <span>Response Time: {data.responseTimeMs}ms</span>
            </div>
          )}
        </div>
        <button 
          onClick={fetchDashboardData} 
          disabled={loading}
          style={{
            background: 'var(--accent-color)',
            color: '#fff',
            border: 'none',
            padding: '10px 20px',
            borderRadius: '8px',
            cursor: 'pointer',
            fontWeight: '600',
            display: 'flex',
            alignItems: 'center',
            gap: '8px',
            transition: 'background 0.2s',
            opacity: loading ? 0.7 : 1
          }}
        >
          <BiRefresh size={20} className={loading ? 'spinner' : ''} style={{ animation: loading ? 'spin 1s linear infinite' : 'none', border: 'none' }}/>
          {loading ? 'Syncing...' : 'Refresh'}
        </button>
      </header>

      {loading && !data ? (
        <div className="loader-container">
          <div className="spinner"></div>
          <div>Aggregating real-time data...</div>
        </div>
      ) : (
        <div className="dashboard-grid">
          {data?.weather && <WeatherWidget data={data.weather} />}
          {data?.crypto && <CryptoWidget data={data.crypto} />}
          {data?.news && <NewsWidget data={data.news} />}
        </div>
      )}
    </div>
  );
};

export default Dashboard;
