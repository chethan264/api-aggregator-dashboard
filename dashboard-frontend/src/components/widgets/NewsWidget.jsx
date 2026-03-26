import React from 'react';
import { BiNews } from 'react-icons/bi';

const NewsWidget = ({ data }) => {
  if (!data || !data.articles) return null;

  return (
    <div className="glass-panel">
      <div className="widget-header">
        <BiNews className="widget-icon" />
        <h2>Top Headlines</h2>
        {data.status && (
          <span className={`status-badge status-${data.status}`}>
            {data.status === 'live' ? '🟢 Live' : '🟠 Cached Data'}
          </span>
        )}
      </div>
      
      <div className="news-list">
        {data.articles.map((article, index) => (
          <a key={index} href={article.url || '#'} target="_blank" rel="noopener noreferrer" className="news-item">
            <div className="news-title">{article.title}</div>
            <div className="news-source">{article.source}</div>
          </a>
        ))}
        {data.articles.length === 0 && (
          <div className="news-title" style={{color: 'var(--text-secondary)'}}>No news available right now.</div>
        )}
      </div>
    </div>
  );
};

export default NewsWidget;
