import React from 'react';
import { WiDaySunny, WiCloudy, WiRain, WiSnow } from 'react-icons/wi';

const getWeatherIcon = (iconCode) => {
  if (!iconCode) return <WiDaySunny className="widget-icon" />;
  if (iconCode.includes('d')) return <WiDaySunny className="widget-icon" />;
  if (iconCode.includes('n')) return <WiCloudy className="widget-icon" />;
  if (iconCode.includes('r')) return <WiRain className="widget-icon" />;
  return <WiCloudy className="widget-icon" />;
};

const WeatherWidget = ({ data }) => {
  if (!data) return null;

  return (
    <div className="glass-panel">
      <div className="widget-header">
        {getWeatherIcon(data.icon)}
        <h2>Local Weather</h2>
        {data.status && (
          <span className={`status-badge status-${data.status}`}>
            {data.status === 'live' ? '🟢 Live' : '🟠 Cached Data'}
          </span>
        )}
      </div>
      
      <div className="weather-info">
        <div className="weather-temp">
          {Math.round(data.temperature)}°C
        </div>
        <div className="weather-details">
          <div className="weather-city">{data.city}</div>
          <div className="weather-desc">{data.description}</div>
        </div>
      </div>
    </div>
  );
};

export default WeatherWidget;
