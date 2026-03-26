package com.example.apiaggregator.controller;

import com.example.apiaggregator.dto.DashboardResponse;
import com.example.apiaggregator.service.DashboardAggregatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@CrossOrigin(origins = "*") // Fixes the Network Error / CORS block from the React frontend
public class DashboardController {

    private final DashboardAggregatorService dashboardAggregatorService;

    public DashboardController(DashboardAggregatorService dashboardAggregatorService) {
        this.dashboardAggregatorService = dashboardAggregatorService;
    }

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(
            @RequestParam(defaultValue = "London") String city,
            @RequestParam(defaultValue = "us") String newsCountry,
            @RequestParam(defaultValue = "technology") String newsCategory,
            @RequestParam(defaultValue = "bitcoin,ethereum") String cryptoIds,
            @RequestParam(defaultValue = "usd") String cryptoCurrencies
    ) {
        DashboardResponse response = dashboardAggregatorService.getDashboardData(city, newsCountry, newsCategory, cryptoIds, cryptoCurrencies);
        return ResponseEntity.ok(response);
    }
}
