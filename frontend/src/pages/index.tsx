import React from 'react';

export default function Home() {
  return (
    <div style={{ padding: '20px', fontFamily: 'system-ui' }}>
      <h1>InvestIQ Platform</h1>
      <p>Stock Analysis & Scoring Dashboard</p>
      
      <div style={{ marginTop: '20px' }}>
        <a href="/dashboard" style={{ 
          display: 'inline-block',
          padding: '10px 20px',
          backgroundColor: '#007bff',
          color: 'white',
          textDecoration: 'none',
          borderRadius: '5px'
        }}>
          Go to Dashboard
        </a>
      </div>
    </div>
  );
}
