package com.example.semanticbooksearch.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.semanticbooksearch.model.Book;
import com.example.semanticbooksearch.model.BookSearchResponse;
import com.example.semanticbooksearch.model.BookSearchResult;
import com.example.semanticbooksearch.service.BookDataLoader;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/books")
public class BookSearchController {

    private final VectorStore vectorStore;
    private final BookDataLoader bookDataLoader;
    private final ObjectMapper objectMapper;

    public BookSearchController(VectorStore vectorStore, BookDataLoader bookDataLoader) {
        this.vectorStore = vectorStore;
        this.bookDataLoader = bookDataLoader;
        this.objectMapper = new ObjectMapper();
    }

    @PostMapping("/load")
    public String loadBooks() {
        return bookDataLoader.loadBooks();
    }

    @GetMapping("/all")
    public List<Book> getAllBooks() {
        return bookDataLoader.getAllBooks();
    }

    @GetMapping("/search")
    public BookSearchResponse searchBooks(
            @RequestParam("q") String query,
            @RequestParam(value = "limit", defaultValue = "5") int limit) {

        // Perform semantic search
        List<Document> results = vectorStore.similaritySearch(query).stream()
                .limit(limit)
                .collect(Collectors.toList());

        // Convert to BookSearchResult
        List<BookSearchResult> bookResults = results.stream()
                .map(this::documentToBookResult)
                .collect(Collectors.toList());

        return new BookSearchResponse(query, bookResults.size(), bookResults);
    }

    @GetMapping("/search/by-genre")
    public BookSearchResponse searchByGenre(
            @RequestParam("q") String query,
            @RequestParam("genre") String genre,
            @RequestParam(value = "limit", defaultValue = "5") int limit) {

        // Perform semantic search with genre filter
        List<Document> allResults = vectorStore.similaritySearch(query);

        List<Document> filteredResults = allResults.stream()
                .filter(doc -> genre.equalsIgnoreCase((String) doc.getMetadata().get("genre")))
                .limit(limit)
                .collect(Collectors.toList());

        List<BookSearchResult> bookResults = filteredResults.stream()
                .map(this::documentToBookResult)
                .collect(Collectors.toList());

        return new BookSearchResponse(
                query + " (genre: " + genre + ")",
                bookResults.size(),
                bookResults);
    }

    @GetMapping("/search/compare")
    public ComparisonResponse compareSearch(
            @RequestParam("q") String query,
            @RequestParam(value = "limit", defaultValue = "3") int limit) {

        // Semantic search
        List<Document> semanticResults = vectorStore.similaritySearch(query).stream()
                .limit(limit)
                .collect(Collectors.toList());

        // Keyword search (filter by title/author containing query)
        List<Book> allBooks = bookDataLoader.getAllBooks();
        List<Book> keywordResults = allBooks.stream()
                .filter(book -> book.title().toLowerCase().contains(query.toLowerCase()) ||
                        book.author().toLowerCase().contains(query.toLowerCase()) ||
                        book.summary().toLowerCase().contains(query.toLowerCase()))
                .limit(limit)
                .collect(Collectors.toList());

        List<BookSearchResult> semanticBookResults = semanticResults.stream()
                .map(this::documentToBookResult)
                .collect(Collectors.toList());

        List<BookSearchResult> keywordBookResults = keywordResults.stream()
                .map(book -> new BookSearchResult(book, 0.0))
                .collect(Collectors.toList());

        return new ComparisonResponse(
                query,
                semanticBookResults,
                keywordBookResults);
    }

    private BookSearchResult documentToBookResult(Document doc) {
        try {
            String bookJson = (String) doc.getMetadata().get("bookJson");
            Book book = objectMapper.readValue(bookJson, Book.class);
            double score = getSimilarityScore(doc);
            return new BookSearchResult(book, score);
        } catch (JsonProcessingException e) {
            // Fallback: construct book from metadata
            Book book = new Book(
                    (String) doc.getMetadata().get("id"),
                    (String) doc.getMetadata().get("title"),
                    (String) doc.getMetadata().get("author"),
                    doc.getText(),
                    (String) doc.getMetadata().get("genre"),
                    (Integer) doc.getMetadata().get("year"));
            return new BookSearchResult(book, getSimilarityScore(doc));
        }
    }

    private double getSimilarityScore(Document doc) {
        Object distance = doc.getMetadata().get("distance");
        if (distance instanceof Number) {
            return 1.0 - ((Number) distance).doubleValue();
        }
        return 0.0;
    }

    public record ComparisonResponse(
            String query,
            List<BookSearchResult> semanticResults,
            List<BookSearchResult> keywordResults) {
    }
}
