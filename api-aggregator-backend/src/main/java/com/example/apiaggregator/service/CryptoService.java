package com.example.apiaggregator.service;

import com.example.apiaggregator.dto.CryptoResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Collections;

@Service
public class CryptoService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${api.crypto.url}")
    private String cryptoUrl;

    private final java.util.Map<String, CryptoResponse> fallbackCache = new java.util.concurrent.ConcurrentHashMap<>();

    public CryptoService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        // Pre-populate realistic seed prices
        java.util.Map<String, java.util.Map<String, Double>> seed = new java.util.concurrent.ConcurrentHashMap<>();
        seed.put("bitcoin", java.util.Collections.singletonMap("usd", 64500.00));
        seed.put("ethereum", java.util.Collections.singletonMap("usd", 3400.50));
        fallbackCache.put("bitcoin,ethereumusd", new CryptoResponse(seed, "fallback"));
    }

    @Cacheable(value = "cryptoCache", key = "#ids + '-' + #currencies")
    @CircuitBreaker(name = "externalApi", fallbackMethod = "cryptoFallback")
    @RateLimiter(name = "externalApi", fallbackMethod = "cryptoFallback")
    @Retry(name = "externalApi", fallbackMethod = "cryptoFallback")
    public CryptoResponse getCryptoPrices(String ids, String currencies) {
        String url = cryptoUrl.replace("{ids}", ids).replace("{currencies}", currencies);
        
        try {
            String jsonResponse = restTemplate.getForObject(url, String.class);
            Map<String, Map<String, Double>> prices = objectMapper.readValue(jsonResponse, new TypeReference<>() {});
            CryptoResponse successResponse = new CryptoResponse(prices, "live");
            fallbackCache.put(ids + currencies, successResponse);
            return successResponse;
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch crypto data");
        }
    }

    public CryptoResponse cryptoFallback(String ids, String currencies, Throwable t) {
        String cacheKey = ids + currencies;
        if (fallbackCache.containsKey(cacheKey)) {
            CryptoResponse cached = fallbackCache.get(cacheKey);
            return new CryptoResponse(cached.prices(), "fallback");
        }
        return new CryptoResponse(Collections.singletonMap("Service Unavailable", Collections.singletonMap("usd", 0.0)), "fallback");
    }
}
