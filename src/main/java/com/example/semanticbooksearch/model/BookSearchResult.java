package com.example.semanticbooksearch.model;

public record BookSearchResult(
        Book book,
        double relevanceScore) {
}
