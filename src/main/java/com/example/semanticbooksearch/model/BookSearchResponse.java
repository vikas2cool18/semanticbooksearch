package com.example.semanticbooksearch.model;

import java.util.List;

public record BookSearchResponse(
        String query,
        int resultsFound,
        List<BookSearchResult> books) {
}
