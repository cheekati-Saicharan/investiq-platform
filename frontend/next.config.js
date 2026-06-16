/** @type {import('next').NextConfig} */
const nextConfig = {
  reactStrictMode: true,
  env: {
    NEXT_PUBLIC_API_URL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8001/api/market-data',
    NEXT_PUBLIC_SCORING_API_URL: process.env.NEXT_PUBLIC_SCORING_API_URL || 'http://localhost:8002/api',
    NEXT_PUBLIC_WS_URL: process.env.NEXT_PUBLIC_WS_URL || 'http://localhost:8002/api/ws',
  },
};

module.exports = nextConfig;
