# Real-Time API Aggregator Dashboard

A production-ready microservices-inspired project that aggregates data from multiple external APIs (OpenWeatherMap, NewsAPI, CoinGecko) into a unified, high-performance real-time dashboard. Built with **Spring Boot 3 (Java 23)** and **React (Vite)**.

## 🚀 Features

- **API Gateway Pattern:** A localized Spring Boot gateway that orchestrates multiple downstream APIs concurrently to minimize latency.
- **Advanced Resilience & Fault Tolerance:** Uses **Resilience4j** (`@CircuitBreaker`, `@RateLimiter`, `@Retry`) to manage external API failures. The system will retry failed downstream calls automatically out-of-the-box before gracefully switching to a Fallback payload.
- **Intelligent Fallback Caching:** Built-in in-memory fallback caches initialized with realistic "Last Known Good" seed data. If an external API is totally unreachable, the backend serves the fallback cache perfectly formatting it with a "Cached Data" status metric, ensuring users never see raw HTTP errors.
- **AOP Performance Logging:** Uses Aspect-Oriented Programming (`LoggingAspect`) to cleanly intercept internal service methods and automatically track execution times for cache-hit versus cache-miss observability.
- **System Metrics & Telemetry:** Injects exact server aggregation response times (ms) natively into the UI.
- **Premium Glassmorphism UI:** Built with React, featuring a sleek dark-mode design that correctly parses live vs. cached statuses with vibrant "🟢 Live" and "🟠 Cached Data" badges.

---

## 🛠️ Architecture Overview

```text
[ React Frontend (Dashboard.jsx) ]
       |
       | (/api/v1/dashboard)
       v
[ Spring Boot Aggregator ] (Calculates Response Time Ms)
       |
       +--> (Concurrent Threads - CompletableFuture)
              |
              +--> [ WeatherService ] --- (@Cacheable / @CircuitBreaker / @Retry) ---> OpenWeatherMap API
              |
              +--> [ NewsService    ] --- (@Cacheable / @CircuitBreaker / @Retry) ---> NewsAPI
              |
              +--> [ CryptoService  ] --- (@Cacheable / @CircuitBreaker / @Retry) ---> CoinGecko API
```

## 📋 Prerequisites

- **Java 23** + Maven
- **Node.js 20+**
- API Keys:
  - OpenWeatherMap API Key
  - NewsAPI API Key

## 🚦 Getting Started

### 1. Backend Setup

1. Open `api-aggregator-backend/src/main/resources/application.yml` and insert your API keys in the placeholder slots.
2. Open a terminal in `api-aggregator-backend`.
3. Run `mvn clean install` to build the application dependencies.
4. Run `mvn spring-boot:run` to start the backend on `http://localhost:8080`.

### 2. Frontend Setup

1. Open a terminal in `dashboard-frontend`.
2. Run `npm install`.
3. Run `npm run dev` to start the Vite development server.
4. Open the `http://localhost:5173` link generated in your terminal to view the dashboard!

## 🛡️ Production-Level Fault Tolerance Demo

To demonstrate the architecture's resilience during an interview:
1. Load the dashboard successfully once to observe the **"🟢 Live"** badges on all widgets.
2. Intentionally provide an incorrect NewsAPI or WeatherAPI key in `application.yml` (or turn off your WiFi entirely).
3. Refresh the UI.
4. **The result:** The frontend will _not_ crash and will _not_ show developer-centric error alerts. Instead, the backend gracefully intercepts the failure, retries 3 times, falls back to its realistic "Last Known Good" cached map, and the frontend updates seamlessly to display a **"🟠 Cached Data"** badge next to the successfully retained data.
