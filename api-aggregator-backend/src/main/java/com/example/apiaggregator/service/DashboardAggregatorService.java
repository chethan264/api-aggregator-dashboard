package com.example.apiaggregator.service;

import com.example.apiaggregator.dto.CryptoResponse;
import com.example.apiaggregator.dto.DashboardResponse;
import com.example.apiaggregator.dto.NewsResponse;
import com.example.apiaggregator.dto.WeatherResponse;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

@Service
public class DashboardAggregatorService {

    private final WeatherService weatherService;
    private final NewsService newsService;
    private final CryptoService cryptoService;

    public DashboardAggregatorService(WeatherService weatherService, NewsService newsService, CryptoService cryptoService) {
        this.weatherService = weatherService;
        this.newsService = newsService;
        this.cryptoService = cryptoService;
    }

    public DashboardResponse getDashboardData(String city, String country, String newsCategory, String cryptoIds, String cryptoCurrencies) {
        long startTime = System.currentTimeMillis();

        // Run API calls concurrently
        CompletableFuture<WeatherResponse> weatherFuture = CompletableFuture.supplyAsync(() -> weatherService.getWeather(city));
        CompletableFuture<NewsResponse> newsFuture = CompletableFuture.supplyAsync(() -> newsService.getNews(country, newsCategory));
        CompletableFuture<CryptoResponse> cryptoFuture = CompletableFuture.supplyAsync(() -> cryptoService.getCryptoPrices(cryptoIds, cryptoCurrencies));

        CompletableFuture.allOf(weatherFuture, newsFuture, cryptoFuture).join();

        long responseTimeMs = System.currentTimeMillis() - startTime;

        try {
            return new DashboardResponse(
                    weatherFuture.get(),
                    newsFuture.get(),
                    cryptoFuture.get(),
                    Instant.now(),
                    responseTimeMs
            );
        } catch (Exception e) {
            throw new RuntimeException("Error aggregating dashboard data", e);
        }
    }
}
