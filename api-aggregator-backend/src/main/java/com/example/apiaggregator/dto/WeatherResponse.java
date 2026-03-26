package com.example.apiaggregator.dto;

public record WeatherResponse(
    String city,
    double temperature,
    String description,
    String icon,
    String status
) {}
