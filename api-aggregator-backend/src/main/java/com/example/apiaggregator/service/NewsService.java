package com.example.apiaggregator.service;

import com.example.apiaggregator.dto.NewsResponse;
import com.fasterxml.jackson.databind.JsonNode;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class NewsService {

    private final RestTemplate restTemplate;

    @Value("${api.news.url}")
    private String newsUrl;

    @Value("${api.news.key}")
    private String apiKey;

    private final java.util.Map<String, NewsResponse> fallbackCache = new java.util.concurrent.ConcurrentHashMap<>();

    public NewsService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        // Pre-populate realistic seed data to ensure UX never sees errors even on cold boot
        fallbackCache.put("ustechnology", new NewsResponse(2, java.util.List.of(
            new NewsResponse.Article("AI Model Reaches New Capabilities in Spatial Reasoning", "https://news.ycombinator.com", "Tech Global"),
            new NewsResponse.Article("Next Generation Quantum Processor Unveiled", "https://news.ycombinator.com", "Silicon Updates")
        ), "fallback"));
    }

    @Cacheable(value = "newsCache", key = "#country + '-' + #category")
    @CircuitBreaker(name = "externalApi", fallbackMethod = "newsFallback")
    @RateLimiter(name = "externalApi", fallbackMethod = "newsFallback")
    @Retry(name = "externalApi", fallbackMethod = "newsFallback")
    public NewsResponse getNews(String country, String category) {
        String url = newsUrl.replace("{country}", country).replace("{category}", category).replace("{apiKey}", apiKey);
        
        try {
            JsonNode response = restTemplate.getForObject(url, JsonNode.class);
            if (response != null && response.has("articles")) {
                int totalResults = response.get("totalResults").asInt();
                List<NewsResponse.Article> articles = new ArrayList<>();
                for (JsonNode articleNode : response.get("articles")) {
                    String title = articleNode.has("title") && !articleNode.get("title").isNull() ? articleNode.get("title").asText() : "No title";
                    String articleUrl = articleNode.has("url") && !articleNode.get("url").isNull() ? articleNode.get("url").asText() : "";
                    String source = articleNode.has("source") && !articleNode.get("source").get("name").isNull() ? articleNode.get("source").get("name").asText() : "Unknown source";
                    
                    articles.add(new NewsResponse.Article(title, articleUrl, source));
                    
                    if (articles.size() >= 5) break; // Only take top 5 news for dashboard
                }
                NewsResponse successResponse = new NewsResponse(totalResults, articles, "live");
                fallbackCache.put(country + category, successResponse);
                return successResponse;
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch news data");
        }
        return new NewsResponse(0, List.of(), "live");
    }

    public NewsResponse newsFallback(String country, String category, Throwable t) {
        String cacheKey = country + category;
        if (fallbackCache.containsKey(cacheKey)) {
            NewsResponse cached = fallbackCache.get(cacheKey);
            return new NewsResponse(cached.totalResults(), cached.articles(), "fallback");
        }
        return new NewsResponse(0, List.of(new NewsResponse.Article("News API Unavailable (Waiting for recovery)", "", "System")), "fallback");
    }
}
