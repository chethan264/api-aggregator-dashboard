package com.example.apiaggregator.dto;

import java.util.Map;

// We'll store it in a generic map since CoinGecko returns dynamic keys based on requested coin
public record CryptoResponse(
    Map<String, Map<String, Double>> prices,
    String status
) {}
