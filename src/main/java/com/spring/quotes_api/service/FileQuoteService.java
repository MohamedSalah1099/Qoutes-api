package com.spring.quotes_api.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spring.quotes_api.exception.QuoteNotFoundException;
import com.spring.quotes_api.model.Quote;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Profile("prod")
public class FileQuoteService implements QuoteService {

    private final String filePath;
    private final ObjectMapper objectMapper;
    private final List<Quote> quotes = new ArrayList<>();
    private final AtomicLong counter = new AtomicLong();
    private final Random random = new Random();

    public FileQuoteService(@Value("${quotes.file-path}") String filePath, ObjectMapper objectMapper) {
        this.filePath = filePath;
        this.objectMapper = objectMapper;
        loadQuotes();
    }

    private void loadQuotes() {
        File file = new File(filePath);
        if (file.exists()) {
            try {
                List<Quote> loadedQuotes = objectMapper.readValue(file, new TypeReference<List<Quote>>() {
                });
                quotes.addAll(loadedQuotes);
                long maxId = quotes.stream().mapToLong(Quote::id).max().orElse(0L);
                counter.set(maxId);
            } catch (IOException e) {
                throw new RuntimeException("Failed to load quotes from file", e);
            }
        }
    }

    private void saveQuotes() {
        try {
            objectMapper.writeValue(new File(filePath), quotes);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save quotes to file", e);
        }
    }

    @Override
    public List<Quote> getAllQuotes() {
        return new ArrayList<>(quotes);
    }

    @Override
    public Quote getRandomQuote() {
        if (quotes.isEmpty()) {
            throw new QuoteNotFoundException("No quotes available");
        }
        return quotes.get(random.nextInt(quotes.size()));
    }

    @Override
    public Quote getQuoteById(Long id) {
        return quotes.stream()
                .filter(q -> q.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new QuoteNotFoundException("Quote with ID " + id + " not found"));
    }

    @Override
    public Quote addQuote(Quote quote) {
        Quote newQuote = new Quote(counter.incrementAndGet(), quote.text(), quote.author());
        quotes.add(newQuote);
        saveQuotes();
        return newQuote;
    }

    @Override
    public void deleteQuote(Long id) {
        boolean removed = quotes.removeIf(q -> q.id().equals(id));
        if (!removed) {
            throw new QuoteNotFoundException("Quote with ID " + id + " not found");
        }
        saveQuotes();
    }
}
