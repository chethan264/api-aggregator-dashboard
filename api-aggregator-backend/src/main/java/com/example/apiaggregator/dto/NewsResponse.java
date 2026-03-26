package com.example.apiaggregator.dto;

import java.util.List;

public record NewsResponse(
    int totalResults,
    List<Article> articles,
    String status
) {
    public record Article(
        String title,
        String url,
        String source
    ) {}
}
