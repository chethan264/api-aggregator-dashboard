package com.example.apiaggregator.dto;

import java.time.Instant;

public record DashboardResponse(
    WeatherResponse weather,
    NewsResponse news,
    CryptoResponse crypto,
    Instant lastUpdated,
    long responseTimeMs
) {}
