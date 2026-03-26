package com.example.apiaggregator.service;

import com.example.apiaggregator.dto.WeatherResponse;
import com.fasterxml.jackson.databind.JsonNode;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WeatherService {

    private final RestTemplate restTemplate;

    @Value("${api.weather.url}")
    private String weatherUrl;

    @Value("${api.weather.key}")
    private String apiKey;

    private final java.util.Map<String, WeatherResponse> fallbackCache = new java.util.concurrent.ConcurrentHashMap<>();

    public WeatherService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        // Pre-populate realistic seed data for initial offline boot
        fallbackCache.put("London", new WeatherResponse("London", 15.5, "Partly cloudy", "02d", "fallback"));
    }

    @Cacheable(value = "weatherCache", key = "#city")
    @CircuitBreaker(name = "externalApi", fallbackMethod = "weatherFallback")
    @RateLimiter(name = "externalApi", fallbackMethod = "weatherFallback")
    @Retry(name = "externalApi", fallbackMethod = "weatherFallback")
    public WeatherResponse getWeather(String city) {
        String url = weatherUrl.replace("{city}", city).replace("{apiKey}", apiKey);
        
        try {
            JsonNode response = restTemplate.getForObject(url, JsonNode.class);
            if (response != null && response.has("main") && response.has("weather")) {
                double temp = response.get("main").get("temp").asDouble();
                String desc = response.get("weather").get(0).get("description").asText();
                String icon = response.get("weather").get(0).get("icon").asText();
                WeatherResponse successResponse = new WeatherResponse(city, temp, desc, icon, "live");
                fallbackCache.put(city, successResponse);
                return successResponse;
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch weather data");
        }
        return new WeatherResponse(city, 0.0, "Unknown", "", "live");
    }

    public WeatherResponse weatherFallback(String city, Throwable t) {
        if (fallbackCache.containsKey(city)) {
            WeatherResponse cached = fallbackCache.get(city);
            return new WeatherResponse(cached.city(), cached.temperature(), cached.description(), cached.icon(), "fallback");
        }
        return new WeatherResponse(city, 0.0, "Service Unavailable (Fallback applied, waiting for recovery)", "", "fallback");
    }
}
