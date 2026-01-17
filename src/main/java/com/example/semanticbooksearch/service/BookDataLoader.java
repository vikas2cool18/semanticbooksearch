package com.example.semanticbooksearch.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.example.semanticbooksearch.model.Book;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class BookDataLoader {

    private final VectorStore vectorStore;
    private final ObjectMapper objectMapper;
    private final List<Book> books;

    public BookDataLoader(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
        this.objectMapper = new ObjectMapper();
        this.books = createBookDataset();
    }

    public String loadBooks() {
        List<Document> documents = new ArrayList<>();

        for (Book book : books) {
            // Create metadata
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("id", book.id());
            metadata.put("title", book.title());
            metadata.put("author", book.author());
            metadata.put("genre", book.genre());
            metadata.put("year", book.publicationYear());

            // Store full book as JSON in metadata
            try {
                metadata.put("bookJson", objectMapper.writeValueAsString(book));
            } catch (JsonProcessingException e) {
                metadata.put("bookJson", "");
            }

            // Use summary as the content to be embedded
            Document doc = new Document(book.summary(), metadata);
            documents.add(doc);
        }

        // Add all documents to vector store
        vectorStore.add(documents);

        return "Successfully loaded " + books.size() + " books into vector store";
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }

    private List<Book> createBookDataset() {
        return List.of(
                // Science Fiction
                new Book(
                        "1",
                        "The Martian Chronicles",
                        "Ray Bradbury",
                        "A collection of interconnected stories about humanity's colonization of Mars, exploring themes of isolation, nostalgia, and the consequences of human expansion into space. Chronicles the transformation of the red planet and the fate of its original inhabitants.",
                        "Science Fiction",
                        1950),
                new Book(
                        "2",
                        "Neuromancer",
                        "William Gibson",
                        "A groundbreaking cyberpunk novel following a washed-up computer hacker hired for one last job in a dystopian future dominated by artificial intelligence and mega-corporations. Explores virtual reality, consciousness, and the merger of human and machine.",
                        "Science Fiction",
                        1984),
                new Book(
                        "3",
                        "The Left Hand of Darkness",
                        "Ursula K. Le Guin",
                        "An envoy from Earth visits a frozen planet where inhabitants can change their gender, exploring themes of sexuality, politics, and what it means to be human. A profound meditation on identity and cultural differences.",
                        "Science Fiction",
                        1969),

                // History
                new Book(
                        "4",
                        "Sapiens: A Brief History of Humankind",
                        "Yuval Noah Harari",
                        "A sweeping narrative of human history from the Stone Age to the modern era, examining how Homo sapiens came to dominate the world through cognitive revolution, agricultural revolution, and scientific revolution. Explores the impact of myths, money, and empires.",
                        "History",
                        2011),
                new Book(
                        "5",
                        "The Guns of August",
                        "Barbara Tuchman",
                        "A detailed account of the first month of World War I, analyzing the political miscalculations and military strategies that led to one of history's deadliest conflicts. Chronicles the decisions of leaders and the experiences of soldiers.",
                        "History",
                        1962),
                new Book(
                        "6",
                        "SPQR: A History of Ancient Rome",
                        "Mary Beard",
                        "A comprehensive examination of ancient Roman civilization, from its mythical founding to the height of its empire. Explores Roman politics, society, culture, and the lives of both emperors and ordinary citizens.",
                        "History",
                        2015),

                // Science
                new Book(
                        "7",
                        "A Brief History of Time",
                        "Stephen Hawking",
                        "An accessible exploration of cosmology, black holes, and the nature of time and space. Discusses the Big Bang theory, quantum mechanics, and the search for a unified theory of physics that explains the universe.",
                        "Science",
                        1988),
                new Book(
                        "8",
                        "The Selfish Gene",
                        "Richard Dawkins",
                        "A revolutionary perspective on evolution, arguing that genes, not organisms, are the fundamental units of natural selection. Introduces the concept of memes and explores how genetic self-interest shapes behavior and society.",
                        "Science",
                        1976),
                new Book(
                        "9",
                        "The Code Breaker",
                        "Walter Isaacson",
                        "The story of CRISPR gene-editing technology and Jennifer Doudna's groundbreaking work that enables scientists to edit DNA. Explores the ethical implications of rewriting the code of life and the future of genetic engineering.",
                        "Science",
                        2021),

                // Fiction
                new Book(
                        "10",
                        "One Hundred Years of Solitude",
                        "Gabriel García Márquez",
                        "A multi-generational saga of the Buendía family in the fictional town of Macondo, blending magical realism with themes of love, power, and the cyclical nature of history. A masterpiece of Latin American literature.",
                        "Fiction",
                        1967),
                new Book(
                        "11",
                        "The Great Gatsby",
                        "F. Scott Fitzgerald",
                        "A tragic love story set in the Jazz Age, exploring themes of wealth, ambition, and the American Dream through the mysterious millionaire Jay Gatsby and his obsession with the beautiful Daisy Buchanan.",
                        "Fiction",
                        1925),
                new Book(
                        "12",
                        "Beloved",
                        "Toni Morrison",
                        "A haunting tale of a former slave haunted by the ghost of her dead daughter, exploring the psychological trauma of slavery and the struggle for identity and freedom in post-Civil War America.",
                        "Fiction",
                        1987),

                // Self-Help / Psychology
                new Book(
                        "13",
                        "Thinking, Fast and Slow",
                        "Daniel Kahneman",
                        "A Nobel Prize winner's exploration of the two systems that drive human thinking: the fast, intuitive system and the slow, deliberate system. Examines cognitive biases, decision-making, and how we can make better choices.",
                        "Psychology",
                        2011),
                new Book(
                        "14",
                        "Atomic Habits",
                        "James Clear",
                        "A practical guide to building good habits and breaking bad ones through tiny changes that compound over time. Explains the science of habit formation and provides strategies for personal transformation.",
                        "Self-Help",
                        2018),
                new Book(
                        "15",
                        "Man's Search for Meaning",
                        "Viktor E. Frankl",
                        "A psychiatrist's memoir of survival in Nazi concentration camps and his development of logotherapy, a philosophy centered on finding meaning in life even in the most brutal circumstances. A profound meditation on human resilience.",
                        "Psychology",
                        1946));
    }
}
